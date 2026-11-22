package com.fintrack.analytics.application;

import com.fintrack.analytics.api.AdvancedAnalyticsDtos.*;
import com.fintrack.budget.domain.Budget;
import com.fintrack.budget.infrastructure.BudgetRepository;
import com.fintrack.savings.domain.SavingsContribution;
import com.fintrack.savings.domain.SavingsGoal;
import com.fintrack.savings.infrastructure.SavingsContributionRepository;
import com.fintrack.savings.infrastructure.SavingsGoalRepository;
import com.fintrack.transaction.domain.Transaction;
import com.fintrack.transaction.infrastructure.TransactionRepository;
import java.math.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdvancedAnalyticsService {
    private static final ZoneId KOLKATA=ZoneId.of("Asia/Kolkata");
    private static final BigDecimal ZERO=BigDecimal.ZERO.setScale(2);
    private final TransactionRepository transactions;
    private final BudgetRepository budgets;
    private final SavingsGoalRepository savingsGoals;
    private final SavingsContributionRepository savingsContributions;

    public AdvancedAnalyticsService(TransactionRepository transactions,BudgetRepository budgets,
                                    SavingsGoalRepository savingsGoals,SavingsContributionRepository savingsContributions){
        this.transactions=transactions;this.budgets=budgets;this.savingsGoals=savingsGoals;this.savingsContributions=savingsContributions;
    }

    @Transactional(readOnly=true)
    public FinancialSummary financialSummary(UUID userId,LocalDate start,LocalDate end){
        validateRange(start,end);
        LocalDate exclusive=end.plusDays(1);
        BigDecimal income=ZERO,expenses=ZERO;
        for(var row:transactions.totalsByType(userId,start,exclusive))
            if(row.getType()==Transaction.Type.INCOME) income=money(row.getTotal());
            else expenses=money(row.getTotal());
        BigDecimal net=income.subtract(expenses);
        BigDecimal savingsRate=income.signum()==0?ZERO:net.divide(income,4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
        long days=ChronoUnit.DAYS.between(start,end)+1;
        long months=Math.max(1,ChronoUnit.MONTHS.between(YearMonth.from(start).atDay(1),YearMonth.from(end).atDay(1))+1);
        BigDecimal averageDaily=money(expenses.divide(BigDecimal.valueOf(days),2,RoundingMode.HALF_UP));
        BigDecimal averageIncome=money(income.divide(BigDecimal.valueOf(months),2,RoundingMode.HALF_UP));
        BigDecimal averageExpenses=money(expenses.divide(BigDecimal.valueOf(months),2,RoundingMode.HALF_UP));
        BigDecimal highest=ZERO;
        var highestRows=transactions.highestExpenseTransactions(userId,start,end,org.springframework.data.domain.PageRequest.of(0,1));
        if(!highestRows.isEmpty()) highest=money(highestRows.getFirst().getAmount());
        long count=transactions.countForPeriod(userId,start,exclusive);
        BigDecimal ratio=expenses.signum()==0?(income.signum()==0?ZERO:income.multiply(new BigDecimal("100"))):
            income.divide(expenses,4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
        return new FinancialSummary(start,end,money(income).toPlainString(),money(expenses).toPlainString(),
            money(net).toPlainString(),money(net).toPlainString(),savingsRate.toPlainString(),
            averageDaily.toPlainString(),averageIncome.toPlainString(),averageExpenses.toPlainString(),
            highest.toPlainString(),count,ratio.toPlainString());
    }

    @Transactional(readOnly=true)
    public CashFlowResponse cashFlow(UUID userId,LocalDate start,LocalDate end,String grouping){
        validateRange(start,end);
        String group=normalizeGrouping(grouping,start,end);
        LocalDate exclusive=end.plusDays(1);
        Map<String,CashFlowPointBuilder> points=new LinkedHashMap<>();
        for(var row:transactions.totalsByDate(userId,start,exclusive)){
            String key=periodKey(row.getDate(),group);
            var builder=points.computeIfAbsent(key,ignored->new CashFlowPointBuilder(key));
            if(row.getType()==Transaction.Type.INCOME) builder.income=builder.income.add(money(row.getTotal()));
            else builder.expenses=builder.expenses.add(money(row.getTotal()));
        }
        List<CashFlowPoint> result=new ArrayList<>();
        if(points.isEmpty()) return new CashFlowResponse(group,start,end,List.of());
        for(var builder:points.values())
            result.add(new CashFlowPoint(builder.period,money(builder.income).toPlainString(),
                money(builder.expenses).toPlainString(),money(builder.income.subtract(builder.expenses)).toPlainString()));
        return new CashFlowResponse(group,start,end,result);
    }

    @Transactional(readOnly=true)
    public CategoryAnalysis categoryAnalysis(UUID userId,LocalDate start,LocalDate end,String type){
        validateRange(start,end);
        Transaction.Type transactionType=parseType(type);
        var rows=transactions.categoryBreakdown(userId,transactionType,start,end.plusDays(1));
        BigDecimal total=ZERO;
        for(var row:rows) total=total.add(money(row.getTotal()));
        List<CategoryPoint> items=new ArrayList<>();
        for(var row:rows){
            BigDecimal amount=money(row.getTotal());
            BigDecimal percentage=total.signum()==0?ZERO:amount.divide(total,4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
            items.add(new CategoryPoint(row.getCategoryId(),row.getCategoryName(),row.getCategoryColor(),
                amount.toPlainString(),percentage.toPlainString(),"0.00"));
        }
        return new CategoryAnalysis(start,end,transactionType.name(),money(total).toPlainString(),items);
    }

    @Transactional(readOnly=true)
    public PeriodComparison periodComparison(UUID userId,LocalDate currentStart,LocalDate currentEnd,
                                             LocalDate previousStart,LocalDate previousEnd){
        validateRange(currentStart,currentEnd);
        if(previousStart==null||previousEnd==null){
            long days=ChronoUnit.DAYS.between(currentStart,currentEnd)+1;
            previousEnd=currentStart.minusDays(1);previousStart=previousEnd.minusDays(days-1);
        }else validateRange(previousStart,previousEnd);
        FinancialSummary current=financialSummary(userId,currentStart,currentEnd);
        FinancialSummary previous=financialSummary(userId,previousStart,previousEnd);
        ChangeValue income=change(previous.totalIncome(),current.totalIncome());
        ChangeValue expenses=change(previous.totalExpenses(),current.totalExpenses());
        ChangeValue net=change(previous.netCashFlow(),current.netCashFlow());
        ChangeValue savings=change(previous.savingsRate(),current.savingsRate());
        var currentCategories=categoryAnalysis(userId,currentStart,currentEnd,"EXPENSE").categories();
        var previousCategories=categoryAnalysis(userId,previousStart,previousEnd,"EXPENSE").categories();
        Map<UUID,CategoryPoint> previousMap=new HashMap<>();
        for(var point:previousCategories) previousMap.put(point.categoryId(),point);
        List<CategoryChange> categoryChanges=new ArrayList<>();
        for(var point:currentCategories)
            categoryChanges.add(new CategoryChange(point.categoryId(),point.categoryName(),
                change(previousMap.containsKey(point.categoryId())?previousMap.get(point.categoryId()).amount():ZERO.toPlainString(),point.amount())));
        return new PeriodComparison(currentStart,currentEnd,previousStart,previousEnd,income,expenses,net,savings,categoryChanges);
    }

    @Transactional(readOnly=true)
    public BudgetPerformance budgetPerformance(UUID userId,LocalDate start,LocalDate end){
        validateRange(start,end);
        List<Budget> owned=budgets.findByUserId(userId);
        List<BudgetPerformanceItem> items=new ArrayList<>();
        BigDecimal totalBudgeted=ZERO,totalSpent=ZERO;
        long onTrack=0,warning=0,exceeded=0;
        for(var budget:owned){
            if(budget.getMonth().isBefore(start.withDayOfMonth(1))||budget.getMonth().isAfter(end.withDayOfMonth(1)))continue;
            BigDecimal spent=budget.getCategory()==null?money(transactions.spendingTotal(userId,budget.getMonth(),budget.getMonth().plusMonths(1)))
                :money(transactions.categorySpending(userId,budget.getCategory().getId(),budget.getMonth(),budget.getMonth().plusMonths(1)));
            BigDecimal limit=money(budget.getAmountLimit());
            BigDecimal remaining=limit.subtract(spent);
            BigDecimal utilization=limit.signum()==0?ZERO:spent.divide(limit,4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
            String status=utilization.compareTo(new BigDecimal("100"))>=0?"EXCEEDED":utilization.compareTo(new BigDecimal("80"))>=0?"WARNING":"ON_TRACK";
            if(status.equals("EXCEEDED")) exceeded++;else if(status.equals("WARNING")) warning++;else onTrack++;
            totalBudgeted=totalBudgeted.add(limit);totalSpent=totalSpent.add(spent);
            items.add(new BudgetPerformanceItem(budget.getId(),budget.getCategory()==null?null:budget.getCategory().getId(),
                budget.getCategory()==null?"Overall":budget.getCategory().getName(),limit.toPlainString(),spent.toPlainString(),
                remaining.toPlainString(),utilization.toPlainString(),status));
        }
        BigDecimal remaining=totalBudgeted.subtract(totalSpent);
        BigDecimal utilization=totalBudgeted.signum()==0?ZERO:totalSpent.divide(totalBudgeted,4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
        return new BudgetPerformance(start,end,totalBudgeted.toPlainString(),totalSpent.toPlainString(),
            remaining.toPlainString(),utilization.toPlainString(),onTrack,warning,exceeded,items);
    }

    @Transactional(readOnly=true)
    public SavingsPerformance savingsPerformance(UUID userId,LocalDate start,LocalDate end){
        validateRange(start,end);
        List<SavingsGoal> owned=savingsGoals.findByUserIdOrderByCreatedAtDesc(userId);
        BigDecimal totalTarget=ZERO,totalSaved=ZERO,totalAdds=ZERO,totalWithdrawals=ZERO;
        long active=0,completed=0,paused=0;
        List<SavingsGoalPerformance> items=new ArrayList<>();
        for(var goal:owned){
            BigDecimal goalAdds=ZERO,goalWithdrawals=ZERO;
            var page=savingsContributions.findByGoalIdOrderByCreatedAtDesc(goal.getId(),Pageable.unpaged());
            for(var contribution:page){
                if(contribution.getCreatedAt()==null)continue;
                LocalDate date=contribution.getCreatedAt().atZone(KOLKATA).toLocalDate();
                if(date.isBefore(start)||date.isAfter(end))continue;
                if(contribution.getType()==SavingsContribution.Type.ADD) goalAdds=goalAdds.add(money(contribution.getAmount()));
                else goalWithdrawals=goalWithdrawals.add(money(contribution.getAmount()));
            }
            totalTarget=totalTarget.add(money(goal.getTargetAmount()));totalSaved=totalSaved.add(money(goal.getCurrentAmount()));
            totalAdds=totalAdds.add(goalAdds);totalWithdrawals=totalWithdrawals.add(goalWithdrawals);
            if(goal.getStatus()==SavingsGoal.Status.ACTIVE)active++;else if(goal.getStatus()==SavingsGoal.Status.COMPLETED)completed++;else if(goal.getStatus()==SavingsGoal.Status.PAUSED)paused++;
            BigDecimal progress=goal.getTargetAmount().signum()==0?ZERO:money(goal.getCurrentAmount()).divide(money(goal.getTargetAmount()),4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
            items.add(new SavingsGoalPerformance(goal.getId(),goal.getName(),money(goal.getTargetAmount()).toPlainString(),
                money(goal.getCurrentAmount()).toPlainString(),progress.toPlainString(),goal.getStatus().name(),
                goalAdds.toPlainString(),goalWithdrawals.toPlainString()));
        }
        BigDecimal overall=totalTarget.signum()==0?ZERO:totalSaved.divide(totalTarget,4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
        return new SavingsPerformance(start,end,totalTarget.toPlainString(),totalSaved.toPlainString(),overall.toPlainString(),
            active,completed,paused,totalAdds.toPlainString(),totalWithdrawals.toPlainString(),items);
    }

    public void validateRange(LocalDate start,LocalDate end){
        if(start==null||end==null||start.isAfter(end))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid date range");
        if(start.isBefore(end.minusYears(5)))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Maximum report range is five years");
    }
    private static Transaction.Type parseType(String type){
        if(type==null||type.isBlank())return Transaction.Type.EXPENSE;
        try{return Transaction.Type.valueOf(type.trim().toUpperCase(Locale.ROOT));}catch(IllegalArgumentException exception){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid transaction type");}
    }
    private static String normalizeGrouping(String grouping,LocalDate start,LocalDate end){
        if(grouping==null||grouping.isBlank()){
            long days=ChronoUnit.DAYS.between(start,end);
            return days<=31?"DAILY":days<=180?"WEEKLY":"MONTHLY";
        }
        if(!List.of("DAILY","WEEKLY","MONTHLY","YEARLY").contains(grouping.toUpperCase(Locale.ROOT)))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid grouping");
        return grouping.toUpperCase(Locale.ROOT);
    }
    private static String periodKey(LocalDate date,String grouping){
        return switch(grouping){
            case "DAILY"->date.toString();
            case "WEEKLY"->date.with(DayOfWeek.MONDAY).toString();
            case "MONTHLY"->date.withDayOfMonth(1).toString();
            default->String.valueOf(date.getYear());
        };
    }
    private static ChangeValue change(String previous,String current){
        BigDecimal oldValue=money(new BigDecimal(previous)),newValue=money(new BigDecimal(current));
        BigDecimal absolute=newValue.subtract(oldValue);
        BigDecimal percentage=oldValue.signum()==0?ZERO:absolute.divide(oldValue.abs(),4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
        return new ChangeValue(money(absolute).toPlainString(),percentage.toPlainString(),absolute.compareTo(ZERO)>0);
    }
    private static BigDecimal money(BigDecimal value){return value==null?ZERO:value.setScale(2,RoundingMode.HALF_UP);}
    private static class CashFlowPointBuilder{final String period;BigDecimal income=ZERO;BigDecimal expenses=ZERO;CashFlowPointBuilder(String period){this.period=period;}}
}

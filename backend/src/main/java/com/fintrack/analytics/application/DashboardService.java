package com.fintrack.analytics.application;

import com.fintrack.analytics.api.DashboardDtos.*;
import com.fintrack.transaction.domain.Transaction;
import com.fintrack.transaction.infrastructure.TransactionRepository;
import java.math.*;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {
    private static final BigDecimal ZERO=BigDecimal.ZERO.setScale(2);
    private final TransactionRepository transactions;
    public DashboardService(TransactionRepository transactions){this.transactions=transactions;}

    @Transactional(readOnly=true)
    public DashboardSummary summary(UUID userId,int year,int month){
        validatePeriod(year,month);
        LocalDate from=LocalDate.of(year,month,1);
        LocalDate to=from.plusMonths(1);
        BigDecimal income=ZERO, expenses=ZERO;
        for(var row:transactions.totalsByType(userId,from,to))
            if(row.getType()==Transaction.Type.INCOME) income=money(row.getTotal());
            else expenses=money(row.getTotal());
        BigDecimal net=income.subtract(expenses);
        BigDecimal savings=income.signum()==0?ZERO:
            net.divide(income,4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
        BigDecimal balance=money(transactions.recordedNetBalance(userId));
        long count=transactions.countForPeriod(userId,from,to);
        return new DashboardSummary(year,month,money(income).toPlainString(),money(expenses).toPlainString(),
            money(net).toPlainString(),savings.toPlainString(),balance.toPlainString(),count);
    }

    @Transactional(readOnly=true)
    public List<RecentTransaction> recent(UUID userId,int limit){
        limit=Math.min(Math.max(limit,1),20);
        return transactions.findByUserIdOrderByTransactionDateDescCreatedAtDesc(
                userId, org.springframework.data.domain.PageRequest.of(0,limit))
            .stream()
            .map(t->new RecentTransaction(t.getId(),t.getType().name(),money(t.getAmount()).toPlainString(),
                t.getCategory().getName(),t.getDescription(),t.getTransactionDate()))
            .toList();
    }

    @Transactional(readOnly=true)
    public MonthlyTrend monthlyTrend(UUID userId,int months){
        months=Math.min(Math.max(months,1),24);
        LocalDate end=LocalDate.now(ZoneId.of("Asia/Kolkata")).withDayOfMonth(1).plusMonths(1);
        List<MonthlyPoint> points=new ArrayList<>();
        for(int offset=months-1;offset>=0;offset--){
            LocalDate start=end.minusMonths(offset+1);
            LocalDate periodEnd=start.plusMonths(1);
            BigDecimal income=ZERO,expenses=ZERO;
            for(var row:transactions.totalsByType(userId,start,periodEnd))
                if(row.getType()==Transaction.Type.INCOME)income=money(row.getTotal());else expenses=money(row.getTotal());
            points.add(new MonthlyPoint(start.getMonth().getDisplayName(TextStyle.SHORT,Locale.ENGLISH),start.getYear(),start.getMonthValue(),
                income.toPlainString(),expenses.toPlainString(),income.subtract(expenses).toPlainString()));
        }
        return new MonthlyTrend(points);
    }

    @Transactional(readOnly=true)
    public ExpenseBreakdown expenseBreakdown(UUID userId,int year,int month){
        validatePeriod(year,month);
        LocalDate from=LocalDate.of(year,month,1),to=from.plusMonths(1);
        List<TransactionRepository.CategoryExpense> rows=transactions.expenseBreakdown(userId,from,to);
        BigDecimal total=rows.stream().map(r->money(r.getTotal())).reduce(ZERO,BigDecimal::add);
        List<ExpenseBreakdownItem> items=new ArrayList<>();
        for(var row:rows){
            BigDecimal amount=money(row.getTotal());
            BigDecimal percentage=total.signum()==0?ZERO:
                amount.divide(total,4,RoundingMode.HALF_UP).multiply(new BigDecimal("100")).setScale(2,RoundingMode.HALF_UP);
            items.add(new ExpenseBreakdownItem(row.getCategoryId().toString(),row.getCategoryName(),
                row.getCategoryColor(),amount.toPlainString(),percentage.toPlainString()));
        }
        return new ExpenseBreakdown(year+"-"+String.format("%02d",month),items,total.toPlainString());
    }

    @Transactional(readOnly=true)
    public IncomeExpenseComparison incomeExpense(UUID userId,int year,int month){
        DashboardSummary summary=summary(userId,year,month);
        return new IncomeExpenseComparison(List.of(new IncomeExpensePoint(
            summary.year()+"-"+String.format("%02d",summary.month()),summary.totalIncome(),summary.totalExpenses())));
    }

    private static void validatePeriod(int year,int month){
        if(year<2000||year>2100||month<1||month>12)
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,"Invalid reporting period");
    }
    private static BigDecimal money(BigDecimal value){
        return value==null?ZERO:value.setScale(2,RoundingMode.HALF_UP);
    }
}

package com.fintrack.report.application;

import com.fintrack.analytics.application.AdvancedAnalyticsService;
import com.fintrack.analytics.api.AdvancedAnalyticsDtos.*;
import com.fintrack.report.api.ReportDtos.*;
import com.fintrack.transaction.domain.Transaction;
import com.fintrack.transaction.infrastructure.TransactionRepository;
import java.io.ByteArrayOutputStream;
import java.math.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReportService {
    private static final BigDecimal ZERO=BigDecimal.ZERO.setScale(2);
    private final TransactionRepository transactions;
    private final AdvancedAnalyticsService analytics;
    public ReportService(TransactionRepository transactions,AdvancedAnalyticsService analytics){this.transactions=transactions;this.analytics=analytics;}

    public void validateRange(LocalDate start,LocalDate end){analytics.validateRange(start,end);}

    @Transactional(readOnly=true)
    public MonthlyReport monthly(UUID userId,LocalDate start,LocalDate end){
        validateRange(start,end);
        FinancialSummary summary=analytics.financialSummary(userId,start,end);
        CategoryAnalysis categories=analytics.categoryAnalysis(userId,start,end,"EXPENSE");
        List<CategoryTotal> totals=categories.categories().stream().map(c->new CategoryTotal(c.categoryId(),c.categoryName(),c.amount(),c.percentage())).toList();
        return new MonthlyReport(start,end,summary.totalIncome(),summary.totalExpenses(),summary.netCashFlow(),
            summary.savingsRate(),totals,summary.transactionCount());
    }

    @Transactional(readOnly=true)
    public AnnualReport annual(UUID userId,LocalDate start,LocalDate end){
        validateRange(start,end);
        FinancialSummary summary=analytics.financialSummary(userId,start,end);
        List<MonthlyTotal> months=new ArrayList<>();
        YearMonth startMonth=YearMonth.from(start),endMonth=YearMonth.from(end);
        for(YearMonth month=startMonth;!month.isAfter(endMonth);month=month.plusMonths(1)){
            LocalDate from=month.atDay(1),to=month.plusMonths(1).atDay(1);
            BigDecimal income=ZERO,expenses=ZERO;
            for(var row:transactions.totalsByType(userId,from,to))
                if(row.getType()==Transaction.Type.INCOME)income=money(row.getTotal());else expenses=money(row.getTotal());
            months.add(new MonthlyTotal(month.toString(),money(income).toPlainString(),money(expenses).toPlainString(),money(income.subtract(expenses)).toPlainString()));
        }
        CategoryAnalysis categories=analytics.categoryAnalysis(userId,start,end,"EXPENSE");
        List<CategoryTotal> totals=categories.categories().stream().map(c->new CategoryTotal(c.categoryId(),c.categoryName(),c.amount(),c.percentage())).toList();
        return new AnnualReport(start,end,summary.totalIncome(),summary.totalExpenses(),summary.netCashFlow(),months,totals);
    }

    @Transactional(readOnly=true)
    public ExpenseReport expenses(UUID userId,LocalDate start,LocalDate end){
        validateRange(start,end);
        CategoryAnalysis categories=analytics.categoryAnalysis(userId,start,end,"EXPENSE");
        List<CategoryTotal> totals=categories.categories().stream().map(c->new CategoryTotal(c.categoryId(),c.categoryName(),c.amount(),c.percentage())).toList();
        Page<Transaction> page=transactions.findByUserIdAndTransactionDateBetween(userId,start,end,PageRequest.of(0,100,Sort.by(Sort.Direction.DESC,"amount")));
        List<ExpenseLine> lines=page.getContent().stream()
            .filter(t->t.getType()==Transaction.Type.EXPENSE)
            .map(t->new ExpenseLine(t.getId(),t.getTransactionDate(),t.getCategory().getName(),t.getDescription(),money(t.getAmount()).toPlainString())).toList();
        return new ExpenseReport(start,end,categories.total(),totals,lines);
    }

    @Transactional(readOnly=true)
    public IncomeReport income(UUID userId,LocalDate start,LocalDate end){
        validateRange(start,end);
        CategoryAnalysis categories=analytics.categoryAnalysis(userId,start,end,"INCOME");
        List<CategoryTotal> totals=categories.categories().stream().map(c->new CategoryTotal(c.categoryId(),c.categoryName(),c.amount(),c.percentage())).toList();
        List<MonthlyTotal> monthly=new ArrayList<>();
        YearMonth startMonth=YearMonth.from(start),endMonth=YearMonth.from(end);
        for(YearMonth month=startMonth;!month.isAfter(endMonth);month=month.plusMonths(1)){
            LocalDate from=month.atDay(1),to=month.plusMonths(1).atDay(1);
            BigDecimal income=ZERO;
            for(var row:transactions.totalsByType(userId,from,to))if(row.getType()==Transaction.Type.INCOME)income=money(row.getTotal());
            monthly.add(new MonthlyTotal(month.toString(),income.toPlainString(),"0.00",income.toPlainString()));
        }
        return new IncomeReport(start,end,categories.total(),totals,monthly);
    }

    public byte[] exportTransactions(UUID userId,LocalDate start,LocalDate end){
        validateRange(start,end);
        StringBuilder csv=new StringBuilder("transaction_id,transaction_date,type,category,description,amount,notes\n");
        Page<Transaction> page=transactions.findByUserIdAndTransactionDateBetween(userId,start,end,PageRequest.of(0,200,Sort.by("transactionDate").descending()));
        for(var transaction:page.getContent())
            csv.append(String.join(",",escape(transaction.getId().toString()),escape(transaction.getTransactionDate().toString()),
                escape(transaction.getType().name()),escape(transaction.getCategory().getName()),escape(transaction.getDescription()),
                escape(money(transaction.getAmount()).toPlainString()),escape(transaction.getNotes()))).append("\n");
        return withUtf8Bom(csv.toString());
    }

    public byte[] exportMonthly(UUID userId,LocalDate start,LocalDate end){
        validateRange(start,end);
        MonthlyReport report=monthly(userId,start,end);
        StringBuilder csv=new StringBuilder("period,income,expenses,net_cash_flow,savings_rate,transaction_count\n");
        csv.append(String.join(",",escape(start+" to "+end),escape(report.income()),escape(report.expenses()),escape(report.netCashFlow()),escape(report.savingsRate()),String.valueOf(report.transactionCount()))).append("\n");
        return withUtf8Bom(csv.toString());
    }

    public byte[] exportAnnual(UUID userId,LocalDate start,LocalDate end){
        AnnualReport report=annual(userId,start,end);
        StringBuilder csv=new StringBuilder("period,income,expenses,net_cash_flow\n");
        for(var month:report.months())
            csv.append(String.join(",",escape(month.period()),escape(month.income()),escape(month.expenses()),escape(month.netCashFlow()))).append("\n");
        return withUtf8Bom(csv.toString());
    }

    public byte[] exportCategory(UUID userId,LocalDate start,LocalDate end,String type){
        validateRange(start,end);
        CategoryAnalysis analysis=analytics.categoryAnalysis(userId,start,end,type);
        StringBuilder csv=new StringBuilder("category_id,category_name,amount,percentage\n");
        for(var category:analysis.categories())
            csv.append(String.join(",",escape(category.categoryId()==null?"":category.categoryId().toString()),escape(category.categoryName()),escape(category.amount()),escape(category.percentage()))).append("\n");
        return withUtf8Bom(csv.toString());
    }

    public byte[] exportBudgets(UUID userId,LocalDate start,LocalDate end){
        validateRange(start,end);
        var performance=analytics.budgetPerformance(userId,start,end);
        StringBuilder csv=new StringBuilder("budget_id,category_name,budgeted,spent,remaining,utilization,status\n");
        for(var budget:performance.budgets())
            csv.append(String.join(",",escape(budget.budgetId().toString()),escape(budget.categoryName()),escape(budget.budgeted()),
                escape(budget.spent()),escape(budget.remaining()),escape(budget.utilization()),escape(budget.status()))).append("\n");
        return withUtf8Bom(csv.toString());
    }

    public byte[] exportSavings(UUID userId,LocalDate start,LocalDate end){
        validateRange(start,end);
        var performance=analytics.savingsPerformance(userId,start,end);
        StringBuilder csv=new StringBuilder("goal_id,goal_name,target_amount,current_amount,progress,status,contributions,withdrawals\n");
        for(var goal:performance.goals())
            csv.append(String.join(",",escape(goal.goalId().toString()),escape(goal.name()),escape(goal.targetAmount()),
                escape(goal.currentAmount()),escape(goal.progress()),escape(goal.status()),escape(goal.contributions()),escape(goal.withdrawals()))).append("\n");
        return withUtf8Bom(csv.toString());
    }

    private static String escape(String value){
        if(value==null)return "";
        String escaped=value.replace("\"","\"\"");
        String trimmed=escaped.stripLeading();
        if(!trimmed.isEmpty()&&(trimmed.startsWith("=")||trimmed.startsWith("+")
            ||trimmed.startsWith("-")||trimmed.startsWith("@")
            ||trimmed.startsWith("\t")||trimmed.startsWith("\r")||trimmed.startsWith("\n")))
            escaped="'"+escaped;
        if(escaped.contains(",")||escaped.contains("\"")||escaped.contains("\n")||escaped.contains("\r"))return "\""+escaped+"\"";
        return escaped;
    }
    private static byte[] withUtf8Bom(String value){
        byte[] text=value.getBytes(StandardCharsets.UTF_8);
        byte[] bom={(byte)0xef,(byte)0xbb,(byte)0xbf};
        byte[] result=new byte[bom.length+text.length];
        System.arraycopy(bom,0,result,0,bom.length);System.arraycopy(text,0,result,bom.length,text.length);
        return result;
    }
    private static BigDecimal money(BigDecimal value){return value==null?ZERO:value.setScale(2,RoundingMode.HALF_UP);}
}

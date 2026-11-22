package com.fintrack.report.api;

import java.time.LocalDate;
import java.util.List;

public final class ReportDtos {
    private ReportDtos() {}
    public record MonthlyReport(LocalDate startDate,LocalDate endDate,String income,String expenses,
                                String netCashFlow,String savingsRate,List<CategoryTotal> categories,long transactionCount){}
    public record AnnualReport(LocalDate startDate,LocalDate endDate,String income,String expenses,
                               String netCashFlow,List<MonthlyTotal> months,List<CategoryTotal> categories){}
    public record ExpenseReport(LocalDate startDate,LocalDate endDate,String total,List<CategoryTotal> categories,
                                List<ExpenseLine> highestExpenses){}
    public record ExpenseLine(java.util.UUID id,LocalDate date,String category,String description,String amount){}
    public record IncomeReport(LocalDate startDate,LocalDate endDate,String total,List<CategoryTotal> categories,
                               List<MonthlyTotal> monthly){}
    public record CategoryTotal(java.util.UUID categoryId,String categoryName,String amount,String percentage){}
    public record MonthlyTotal(String period,String income,String expenses,String netCashFlow){}
}

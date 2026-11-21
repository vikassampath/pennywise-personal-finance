package com.fintrack.analytics.api;

import java.util.List;

public final class DashboardDtos {
    private DashboardDtos() {}
    public record DashboardSummary(int year,int month,String totalIncome,String totalExpenses,String netCashFlow,
                                   String savingsRate,String recordedNetBalance,long transactionCount){}
    public record RecentTransaction(java.util.UUID id,String type,String amount,String categoryName,
                                    String description,java.time.LocalDate transactionDate){}
    public record MonthlyPoint(String month,int year,int monthNumber,String income,String expenses,String netCashFlow){}
    public record MonthlyTrend(List<MonthlyPoint> points){}
    public record ExpenseBreakdownItem(String categoryId,String categoryName,String color,String amount,
                                       String percentage){}
    public record ExpenseBreakdown(String period,List<ExpenseBreakdownItem> items,String totalExpenses){}
    public record IncomeExpensePoint(String label,String income,String expenses){}
    public record IncomeExpenseComparison(List<IncomeExpensePoint> points){}
}

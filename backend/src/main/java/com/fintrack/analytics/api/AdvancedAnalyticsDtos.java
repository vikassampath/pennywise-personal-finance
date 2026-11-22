package com.fintrack.analytics.api;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class AdvancedAnalyticsDtos {
    private AdvancedAnalyticsDtos() {}
    public record FinancialSummary(
        LocalDate startDate, LocalDate endDate, String totalIncome, String totalExpenses,
        String netCashFlow, String savingsAmount, String savingsRate,
        String averageDailySpending, String averageMonthlyIncome, String averageMonthlyExpenses,
        String highestExpense, long transactionCount, String incomeExpenseRatio) {}
    public record CashFlowPoint(String period, String income, String expenses, String netCashFlow) {}
    public record CashFlowResponse(String grouping, LocalDate startDate, LocalDate endDate,
                                   List<CashFlowPoint> points) {}
    public record CategoryPoint(UUID categoryId, String categoryName, String categoryColor,
                                String amount, String percentage, String trend) {}
    public record CategoryAnalysis(LocalDate startDate, LocalDate endDate, String transactionType,
                                   String total, List<CategoryPoint> categories) {}
    public record ChangeValue(String absolute, String percentage, boolean increased) {}
    public record PeriodComparison(LocalDate currentStart, LocalDate currentEnd,
                                   LocalDate previousStart, LocalDate previousEnd,
                                   ChangeValue income, ChangeValue expenses, ChangeValue netCashFlow,
                                   ChangeValue savingsRate, List<CategoryChange> categories) {}
    public record CategoryChange(UUID categoryId, String categoryName, ChangeValue spending) {}
    public record BudgetPerformanceItem(UUID budgetId, UUID categoryId, String categoryName,
                                        String budgeted, String spent, String remaining,
                                        String utilization, String status) {}
    public record BudgetPerformance(LocalDate startDate, LocalDate endDate, String totalBudgeted,
                                    String totalSpent, String remaining, String overallUtilization,
                                    long onTrack, long warning, long exceeded,
                                    List<BudgetPerformanceItem> budgets) {}
    public record SavingsGoalPerformance(UUID goalId, String name, String targetAmount,
                                         String currentAmount, String progress, String status,
                                         String contributions, String withdrawals) {}
    public record SavingsPerformance(LocalDate startDate, LocalDate endDate, String totalTarget,
                                     String totalSaved, String overallProgress, long activeGoals,
                                     long completedGoals, long pausedGoals, String contributions,
                                     String withdrawals, List<SavingsGoalPerformance> goals) {}
}

package com.fintrack.budget.api;

import jakarta.validation.constraints.*;
import java.util.*;

public final class BudgetDtos {
    private BudgetDtos(){}
    public record CreateBudgetRequest(@NotNull @DecimalMin("0.01") @Digits(integer=17,fraction=2) java.math.BigDecimal amountLimit,
                                      @Min(2000) @Max(2100) int year,@Min(1) @Max(12) int month,
                                      UUID categoryId){}
    public record UpdateBudgetRequest(@NotNull @DecimalMin("0.01") @Digits(integer=17,fraction=2) java.math.BigDecimal amountLimit,
                                      @Min(2000) @Max(2100) int year,@Min(1) @Max(12) int month,
                                      UUID categoryId){}
    public record BudgetResponse(UUID id,UUID categoryId,String categoryName,String type,String month,
                                 String amountLimit,String currency,String actualSpending,String remaining,
                                 String utilizationPercentage,String status){}
    public record BudgetSummary(int year,int month,String totalSpending,String overallBudgetLimit,
                                String overallBudgetUtilization,String remainingOverallBudget,
                                List<BudgetResponse> categoryBudgets,long warningCount,long exceededCount){}
}

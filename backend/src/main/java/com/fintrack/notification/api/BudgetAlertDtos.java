package com.fintrack.notification.api;

import java.util.UUID;

public final class BudgetAlertDtos {
    private BudgetAlertDtos(){}
    public record BudgetAlertResponse(UUID id,UUID budgetId,String alertType,String message,boolean read,String createdAt){}
}

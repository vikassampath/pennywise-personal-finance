package com.fintrack.budget.application;

import java.time.LocalDate;
import java.util.UUID;

public record BudgetPeriodChangedEvent(UUID userId, LocalDate month) {}

package com.fintrack.savings.api;

import com.fintrack.savings.domain.SavingsContribution.Type;
import com.fintrack.savings.domain.SavingsGoal.Status;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class SavingsDtos {
    private SavingsDtos() {}
    public record GoalRequest(@NotBlank @Size(max=200) String name, @Size(max=1000) String description,
        @NotNull @DecimalMin("0.01") @Digits(integer=17, fraction=2) BigDecimal targetAmount,
        @FutureOrPresent LocalDate targetDate) {}
    public record ContributionRequest(@NotNull @DecimalMin("0.01") @Digits(integer=17, fraction=2) BigDecimal amount,
        @Size(max=500) String note) {}
    public record GoalResponse(UUID id, String name, String description, String targetAmount, String currentAmount,
        LocalDate targetDate, Status status) {}
    public record ContributionResponse(UUID id, Type type, String amount, String note, Instant createdAt) {}
    public record ContributionPage(List<ContributionResponse> content, int page, int size, long totalElements, int totalPages) {}
}

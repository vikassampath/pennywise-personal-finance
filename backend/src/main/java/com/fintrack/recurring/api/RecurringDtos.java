package com.fintrack.recurring.api;
import com.fintrack.recurring.domain.RecurringTransaction.Frequency;
import com.fintrack.transaction.domain.Transaction.Type;
import jakarta.validation.constraints.*;
import java.math.BigDecimal; import java.time.*; import java.util.*;
public final class RecurringDtos{
 private RecurringDtos(){}
 public record Request(@NotBlank @Size(max=200) String title,@Size(max=1000) String description,@NotNull @DecimalMin("0.01") @Digits(integer=17,fraction=2) BigDecimal amount,
  @NotNull Type type,@NotNull UUID categoryId,@NotNull Frequency frequency,@Min(1) @Max(365) int interval,@NotNull LocalDate startDate,@FutureOrPresent LocalDate endDate){}
 public record Response(UUID id,String title,String description,String amount,Type type,UUID categoryId,String categoryName,Frequency frequency,int interval,LocalDate startDate,LocalDate nextExecutionDate,LocalDate endDate,boolean active){}
 public record OccurrenceResponse(UUID id,LocalDate scheduledDate,UUID transactionId,boolean skipped,Instant createdAt){}
 public record OccurrencePage(List<OccurrenceResponse> content,int page,int size,long totalElements,int totalPages){}
}

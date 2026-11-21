package com.fintrack.transaction.api;

import com.fintrack.transaction.domain.Transaction.Type;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public final class TransactionDtos {
    private TransactionDtos() {}
    public record CreateTransactionRequest(@NotNull Type type,@NotNull @DecimalMin("0.01") @Digits(integer=17,fraction=2)
        BigDecimal amount,@NotNull UUID categoryId,@NotBlank @Size(max=500) String description,@Size(max=5000) String notes,
        @NotNull LocalDate transactionDate){}
    public record UpdateTransactionRequest(@NotNull Type type,@NotNull @DecimalMin("0.01") @Digits(integer=17,fraction=2)
        BigDecimal amount,@NotNull UUID categoryId,@NotBlank @Size(max=500) String description,@Size(max=5000) String notes,
        @NotNull LocalDate transactionDate){}
    public record TransactionResponse(UUID id,Type type,String amount,UUID categoryId,String categoryName,
        String description,String notes,LocalDate transactionDate){}
    public record PageResponse<T>(List<T> content,int page,int size,long totalElements,int totalPages,boolean first,boolean last){}
}

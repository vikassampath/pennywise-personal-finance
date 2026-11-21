package com.fintrack.transaction.api;

import com.fintrack.transaction.api.TransactionDtos.*;
import com.fintrack.transaction.application.TransactionService;
import com.fintrack.transaction.domain.Transaction;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final TransactionService service;
    public TransactionController(TransactionService service){this.service=service;}
    @PostMapping public ResponseEntity<TransactionResponse> create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody CreateTransactionRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(UUID.fromString(jwt.getSubject()),request));
    }
    @GetMapping("/{id}") public TransactionResponse get(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){
        return service.get(UUID.fromString(jwt.getSubject()),id);
    }
    @PutMapping("/{id}") public TransactionResponse update(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@Valid @RequestBody UpdateTransactionRequest request){
        return service.update(UUID.fromString(jwt.getSubject()),id,request);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){
        service.delete(UUID.fromString(jwt.getSubject()),id);return ResponseEntity.noContent().build();
    }
    @GetMapping public PageResponse<TransactionResponse> list(@AuthenticationPrincipal Jwt jwt,
        @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,
        @RequestParam(defaultValue="transactionDate") String sort,@RequestParam(defaultValue="desc") String direction,
        @RequestParam(required=false) Transaction.Type transactionType,@RequestParam(required=false) UUID categoryId,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fromDate,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate toDate,
        @RequestParam(required=false) String search){
        return service.list(UUID.fromString(jwt.getSubject()),page,size,sort,direction,transactionType,categoryId,fromDate,toDate,search);
    }
}

package com.fintrack.budget.api;

import com.fintrack.budget.api.BudgetDtos.*;
import com.fintrack.budget.application.BudgetService;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/budgets")
public class BudgetController {
    private final BudgetService budgets;
    public BudgetController(BudgetService budgets){this.budgets=budgets;}
    @GetMapping public List<BudgetResponse> list(@AuthenticationPrincipal Jwt jwt,@RequestParam(required=false) Integer year,
        @RequestParam(required=false) Integer month,@RequestParam(required=false) UUID categoryId,@RequestParam(required=false) String budgetType){
        return budgets.list(UUID.fromString(jwt.getSubject()),year,month,categoryId,budgetType);
    }
    @PostMapping public ResponseEntity<BudgetResponse> create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody CreateBudgetRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(budgets.create(UUID.fromString(jwt.getSubject()),request));
    }
    @GetMapping("/{id}") public BudgetResponse get(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){
        return budgets.get(UUID.fromString(jwt.getSubject()),id);
    }
    @PutMapping("/{id}") public BudgetResponse update(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@Valid @RequestBody UpdateBudgetRequest request){
        return budgets.update(UUID.fromString(jwt.getSubject()),id,request);
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id){
        budgets.delete(UUID.fromString(jwt.getSubject()),id);return ResponseEntity.noContent().build();
    }
    @GetMapping("/summary") public BudgetSummary summary(@AuthenticationPrincipal Jwt jwt,@RequestParam(required=false) Integer year,@RequestParam(required=false) Integer month){
        java.time.YearMonth current=java.time.YearMonth.now(java.time.ZoneId.of("Asia/Kolkata"));
        return budgets.summary(UUID.fromString(jwt.getSubject()),year==null?current.getYear():year,month==null?current.getMonthValue():month);
    }
}

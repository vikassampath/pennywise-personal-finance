package com.fintrack.analytics.api;

import com.fintrack.analytics.api.AdvancedAnalyticsDtos.*;
import com.fintrack.analytics.application.AdvancedAnalyticsService;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/analytics")
public class AdvancedAnalyticsController {
    private final AdvancedAnalyticsService service;
    public AdvancedAnalyticsController(AdvancedAnalyticsService service){this.service=service;}
    private UUID user(Jwt jwt){return UUID.fromString(jwt.getSubject());}

    @GetMapping("/financial-summary")
    public FinancialSummary financialSummary(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate){
        return service.financialSummary(user(jwt),startDate,endDate);
    }
    @GetMapping("/cash-flow")
    public CashFlowResponse cashFlow(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,
        @RequestParam(required=false) String grouping){
        return service.cashFlow(user(jwt),startDate,endDate,grouping);
    }
    @GetMapping("/category-spending")
    public CategoryAnalysis categorySpending(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,
        @RequestParam(defaultValue="EXPENSE") String type){
        return service.categoryAnalysis(user(jwt),startDate,endDate,type);
    }
    @GetMapping("/period-comparison")
    public PeriodComparison periodComparison(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate previousStart,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate previousEnd){
        return service.periodComparison(user(jwt),startDate,endDate,previousStart,previousEnd);
    }
    @GetMapping("/budget-performance")
    public BudgetPerformance budgetPerformance(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate){
        return service.budgetPerformance(user(jwt),startDate,endDate);
    }
    @GetMapping("/savings-performance")
    public SavingsPerformance savingsPerformance(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate){
        return service.savingsPerformance(user(jwt),startDate,endDate);
    }
}

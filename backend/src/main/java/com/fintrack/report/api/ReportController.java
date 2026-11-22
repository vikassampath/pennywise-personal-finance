package com.fintrack.report.api;

import com.fintrack.analytics.application.AdvancedAnalyticsService;
import com.fintrack.analytics.api.AdvancedAnalyticsDtos.*;
import com.fintrack.report.api.ReportDtos.*;
import com.fintrack.report.application.ReportService;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {
    private final ReportService reports;
    private final AdvancedAnalyticsService analytics;
    public ReportController(ReportService reports,AdvancedAnalyticsService analytics){this.reports=reports;this.analytics=analytics;}
    private UUID user(Jwt jwt){return UUID.fromString(jwt.getSubject());}

    @GetMapping("/monthly") public MonthlyReport monthly(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate){return reports.monthly(user(jwt),startDate,endDate);}
    @GetMapping("/annual") public AnnualReport annual(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate){return reports.annual(user(jwt),startDate,endDate);}
    @GetMapping("/expenses") public ExpenseReport expenses(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate){return reports.expenses(user(jwt),startDate,endDate);}
    @GetMapping("/income") public IncomeReport income(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate){return reports.income(user(jwt),startDate,endDate);}
    @GetMapping("/budgets") public com.fintrack.analytics.api.AdvancedAnalyticsDtos.BudgetPerformance budgets(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate){
        return analytics.budgetPerformance(user(jwt),startDate,endDate);
    }
    @GetMapping("/savings") public SavingsPerformance savings(@AuthenticationPrincipal Jwt jwt,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate){
        return analytics.savingsPerformance(user(jwt),startDate,endDate);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@AuthenticationPrincipal Jwt jwt,
        @RequestParam(defaultValue="transactions") String report,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,
        @RequestParam(defaultValue="EXPENSE") String type){
        byte[] body=switch(report.toLowerCase(java.util.Locale.ROOT)){
            case "transactions"->reports.exportTransactions(user(jwt),startDate,endDate);
            case "monthly-summary","monthly"->reports.exportMonthly(user(jwt),startDate,endDate);
            case "annual-summary","annual"->reports.exportAnnual(user(jwt),startDate,endDate);
            case "expense-breakdown","expenses"->reports.exportCategory(user(jwt),startDate,endDate,"EXPENSE");
            case "income-breakdown","income"->reports.exportCategory(user(jwt),startDate,endDate,"INCOME");
            case "budget-performance","budgets"->reports.exportBudgets(user(jwt),startDate,endDate);
            case "savings-performance","savings","savings-goal-contributions"->reports.exportSavings(user(jwt),startDate,endDate);
            default->throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"Unsupported report type");
        };
        String filename="pennywise-"+report+"-"+startDate+"-"+endDate+".csv";
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE,"text/csv;charset=UTF-8")
            .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(filename).build().toString()).body(body);
    }
}

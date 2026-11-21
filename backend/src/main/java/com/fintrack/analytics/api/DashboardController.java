package com.fintrack.analytics.api;

import com.fintrack.analytics.api.DashboardDtos.*;
import com.fintrack.analytics.application.DashboardService;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class DashboardController {
    private final DashboardService dashboard;
    public DashboardController(DashboardService dashboard){this.dashboard=dashboard;}

    @GetMapping("/dashboard/summary")
    public DashboardSummary summary(@AuthenticationPrincipal Jwt jwt,@RequestParam(required=false) Integer year,@RequestParam(required=false) Integer month){
        YearMonth current=YearMonth.now(ZoneId.of("Asia/Kolkata"));
        return dashboard.summary(UUID.fromString(jwt.getSubject()),year==null?current.getYear():year,month==null?current.getMonthValue():month);
    }
    @GetMapping("/dashboard/recent-transactions")
    public java.util.List<RecentTransaction> recent(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="5") int limit){
        return dashboard.recent(UUID.fromString(jwt.getSubject()),limit);
    }
    @GetMapping("/analytics/monthly-trend")
    public MonthlyTrend trend(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="6") int months){
        return dashboard.monthlyTrend(UUID.fromString(jwt.getSubject()),months);
    }
    @GetMapping("/analytics/expense-breakdown")
    public ExpenseBreakdown breakdown(@AuthenticationPrincipal Jwt jwt,@RequestParam(required=false) Integer year,@RequestParam(required=false) Integer month){
        YearMonth current=YearMonth.now(ZoneId.of("Asia/Kolkata"));
        return dashboard.expenseBreakdown(UUID.fromString(jwt.getSubject()),year==null?current.getYear():year,month==null?current.getMonthValue():month);
    }
    @GetMapping("/analytics/income-expense")
    public IncomeExpenseComparison comparison(@AuthenticationPrincipal Jwt jwt,@RequestParam(required=false) Integer year,@RequestParam(required=false) Integer month){
        YearMonth current=YearMonth.now(ZoneId.of("Asia/Kolkata"));
        return dashboard.incomeExpense(UUID.fromString(jwt.getSubject()),year==null?current.getYear():year,month==null?current.getMonthValue():month);
    }
}

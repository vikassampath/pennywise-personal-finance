package com.fintrack.report.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fintrack.analytics.application.AdvancedAnalyticsService;
import com.fintrack.transaction.domain.Transaction;
import com.fintrack.category.domain.Category;
import com.fintrack.transaction.infrastructure.TransactionRepository;
import com.fintrack.user.domain.AppUser;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class ReportServiceTests {
    @Mock TransactionRepository transactions;
    @Mock AdvancedAnalyticsService analytics;

    @Test
    void escapesCsvDescriptionsQuotesCommasAndNewlines() {
        java.util.UUID userId=java.util.UUID.randomUUID();
        LocalDate start=LocalDate.of(2026,11,1),end=LocalDate.of(2026,11,30);
        AppUser user=new AppUser("owner@example.com","hash","Owner");
        Category category=new Category(user,"Food","EXPENSE".equals("EXPENSE")?Category.Type.EXPENSE:Category.Type.INCOME,"#123456","circle");
        Transaction transaction=new Transaction(user,category,Transaction.Type.EXPENSE,new BigDecimal("12.50"),
            "Groceries, \"weekly\"\nmarket",null,start);
        when(transactions.findByUserIdAndTransactionDateBetween(eq(userId),eq(start),eq(end),any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(transaction)));
        var service=new ReportService(transactions,analytics);

        String csv=new String(service.exportTransactions(userId,start,end),java.nio.charset.StandardCharsets.UTF_8);

        assertThat(csv).contains("transaction_id,transaction_date");
        assertThat(csv).contains("\"Groceries, \"\"weekly\"\"\nmarket\"");
    }

    @Test
    void returnsUtf8CsvHeadersForMonthlySummary() {
        java.util.UUID userId=java.util.UUID.randomUUID();
        LocalDate start=LocalDate.of(2026,11,1),end=LocalDate.of(2026,11,30);
        when(analytics.financialSummary(eq(userId),eq(start),eq(end))).thenReturn(
            new com.fintrack.analytics.api.AdvancedAnalyticsDtos.FinancialSummary(
                start,end,"100.00","40.00","60.00","60.00","60.00","1.33","100.00","40.00","40.00",2,"250.00"));
        when(analytics.categoryAnalysis(eq(userId),eq(start),eq(end),eq("EXPENSE"))).thenReturn(
            new com.fintrack.analytics.api.AdvancedAnalyticsDtos.CategoryAnalysis(start,end,"EXPENSE","40.00",List.of()));
        var service=new ReportService(transactions,analytics);

        String csv=new String(service.exportMonthly(userId,start,end),java.nio.charset.StandardCharsets.UTF_8);

        assertThat(csv).contains("period,income,expenses,net_cash_flow,savings_rate,transaction_count");
    }

    @Test
    void prefixesSpreadsheetFormulaCharacters() {
        java.lang.reflect.Method escape;
        try {
            escape=ReportService.class.getDeclaredMethod("escape",String.class);
            escape.setAccessible(true);
            assertThat((String)escape.invoke(null,"=SUM(A1:A2)")).startsWith("'=");
            assertThat((String)escape.invoke(null,"+1+1")).startsWith("'+" );
            assertThat((String)escape.invoke(null,"@cmd")).startsWith("'@");
        } catch(java.lang.reflect.InvocationTargetException|NoSuchMethodException|IllegalAccessException exception) {
            throw new AssertionError(exception);
        }
    }
}

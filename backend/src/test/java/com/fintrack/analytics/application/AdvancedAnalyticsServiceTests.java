package com.fintrack.analytics.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fintrack.budget.infrastructure.BudgetRepository;
import com.fintrack.savings.infrastructure.SavingsContributionRepository;
import com.fintrack.savings.infrastructure.SavingsGoalRepository;
import com.fintrack.transaction.infrastructure.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdvancedAnalyticsServiceTests {
    @Mock TransactionRepository transactions;
    @Mock BudgetRepository budgets;
    @Mock SavingsGoalRepository savingsGoals;
    @Mock SavingsContributionRepository savingsContributions;

    @Test
    void calculatesSummaryAndHandlesZeroIncome() {
        UUID userId=UUID.randomUUID();
        LocalDate start=LocalDate.of(2026,11,1),end=LocalDate.of(2026,11,30);
        when(transactions.totalsByType(userId,start,end.plusDays(1))).thenReturn(List.of());
        when(transactions.countForPeriod(userId,start,end.plusDays(1))).thenReturn(0L);
        when(transactions.highestExpenseTransactions(eq(userId),eq(start),eq(end),any())).thenReturn(List.of());
        var service=new AdvancedAnalyticsService(transactions,budgets,savingsGoals,savingsContributions);

        var summary=service.financialSummary(userId,start,end);

        assertThat(summary.totalIncome()).isEqualTo("0.00");
        assertThat(summary.totalExpenses()).isEqualTo("0.00");
        assertThat(summary.savingsRate()).isEqualTo("0.00");
        assertThat(summary.averageDailySpending()).isEqualTo("0.00");
    }

    @Test
    void calculatesPositiveAndNegativeCashFlow() {
        UUID userId=UUID.randomUUID();
        LocalDate start=LocalDate.of(2026,11,1),end=LocalDate.of(2026,11,2);
        var positive=new TransactionRepository.DatedTotal() {
            public LocalDate getDate(){return start;}
            public com.fintrack.transaction.domain.Transaction.Type getType(){return com.fintrack.transaction.domain.Transaction.Type.INCOME;}
            public BigDecimal getTotal(){return new BigDecimal("100.00");}
        };
        var negative=new TransactionRepository.DatedTotal() {
            public LocalDate getDate(){return end;}
            public com.fintrack.transaction.domain.Transaction.Type getType(){return com.fintrack.transaction.domain.Transaction.Type.EXPENSE;}
            public BigDecimal getTotal(){return new BigDecimal("40.00");}
        };
        when(transactions.totalsByDate(userId,start,end.plusDays(1))).thenReturn(List.of(positive,negative));
        var service=new AdvancedAnalyticsService(transactions,budgets,savingsGoals,savingsContributions);

        var cashFlow=service.cashFlow(userId,start,end,"DAILY");

        assertThat(cashFlow.points()).hasSize(2);
        assertThat(cashFlow.points().get(0).netCashFlow()).isEqualTo("100.00");
        assertThat(cashFlow.points().get(1).netCashFlow()).isEqualTo("-40.00");
    }

    @Test
    void rejectsReversedAndOversizedRanges() {
        var service=new AdvancedAnalyticsService(transactions,budgets,savingsGoals,savingsContributions);
        org.assertj.core.api.Assertions.assertThatThrownBy(
            () -> service.validateRange(LocalDate.of(2026,12,1),LocalDate.of(2026,11,1)))
            .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
        org.assertj.core.api.Assertions.assertThatThrownBy(
            () -> service.validateRange(LocalDate.of(2019,1,1),LocalDate.of(2026,1,1)))
            .isInstanceOf(org.springframework.web.server.ResponseStatusException.class);
    }
}

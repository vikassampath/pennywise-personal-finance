package com.fintrack.analytics.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.fintrack.transaction.infrastructure.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTests {
    @Mock TransactionRepository transactions;

    @Test
    void calculatesMonthlyTotalsAndSavingsRate() {
        UUID userId=UUID.randomUUID();
        var income=mock(TransactionRepository.MoneyTotal.class);
        var expense=mock(TransactionRepository.MoneyTotal.class);
        when(income.getType()).thenReturn(com.fintrack.transaction.domain.Transaction.Type.INCOME);
        when(income.getTotal()).thenReturn(new BigDecimal("100000"));
        when(expense.getType()).thenReturn(com.fintrack.transaction.domain.Transaction.Type.EXPENSE);
        when(expense.getTotal()).thenReturn(new BigDecimal("30000"));
        when(transactions.totalsByType(eq(userId),eq(LocalDate.of(2026,11,1)),eq(LocalDate.of(2026,12,1))))
            .thenReturn(List.of(income,expense));
        when(transactions.recordedNetBalance(userId)).thenReturn(new BigDecimal("70000"));
        when(transactions.countForPeriod(eq(userId),eq(LocalDate.of(2026,11,1)),eq(LocalDate.of(2026,12,1))))
            .thenReturn(3L);

        var result=new DashboardService(transactions).summary(userId,2026,11);

        assertThat(result.totalIncome()).isEqualTo("100000.00");
        assertThat(result.totalExpenses()).isEqualTo("30000.00");
        assertThat(result.netCashFlow()).isEqualTo("70000.00");
        assertThat(result.savingsRate()).isEqualTo("70.00");
        assertThat(result.recordedNetBalance()).isEqualTo("70000.00");
        assertThat(result.transactionCount()).isEqualTo(3);
    }

    @Test
    void handlesZeroIncomeWithoutDivisionByZero() {
        UUID userId=UUID.randomUUID();
        when(transactions.totalsByType(eq(userId),eq(LocalDate.of(2026,11,1)),eq(LocalDate.of(2026,12,1))))
            .thenReturn(List.of());
        when(transactions.recordedNetBalance(userId)).thenReturn(BigDecimal.ZERO);
        when(transactions.countForPeriod(eq(userId),eq(LocalDate.of(2026,11,1)),eq(LocalDate.of(2026,12,1))))
            .thenReturn(0L);

        var result=new DashboardService(transactions).summary(userId,2026,11);

        assertThat(result.totalIncome()).isEqualTo("0.00");
        assertThat(result.totalExpenses()).isEqualTo("0.00");
        assertThat(result.savingsRate()).isEqualTo("0.00");
        assertThat(result.transactionCount()).isZero();
    }
}

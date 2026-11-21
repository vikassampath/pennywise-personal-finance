package com.fintrack.budget.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import com.fintrack.budget.infrastructure.BudgetRepository;
import com.fintrack.category.infrastructure.CategoryRepository;
import com.fintrack.notification.infrastructure.BudgetAlertRepository;
import com.fintrack.transaction.infrastructure.TransactionRepository;
import com.fintrack.user.infrastructure.AppUserRepository;
import com.fintrack.budget.domain.Budget;
import com.fintrack.user.domain.AppUser;
import com.fintrack.category.domain.Category;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTests {
    @Mock BudgetRepository budgets;
    @Mock CategoryRepository categories;
    @Mock AppUserRepository users;
    @Mock TransactionRepository transactions;
    @Mock BudgetAlertRepository alerts;

    @Test
    void calculatesExactAndOverspentCategoryStatus() {
        UUID userId=UUID.randomUUID();
        AppUser user=new AppUser("test@example.com","hash","Test");
        Category category=new Category(user,"Food",Category.Type.EXPENSE,"#123456","circle");
        Budget budget=new Budget(user,category,new BigDecimal("2000"),LocalDate.of(2026,11,1));

        when(transactions.categorySpending(eq(userId),eq(category.getId()),
            eq(LocalDate.of(2026,11,1)),eq(LocalDate.of(2026,12,1))))
            .thenReturn(new BigDecimal("2100"));
        when(budgets.findByUserIdAndMonth(eq(userId),eq(LocalDate.of(2026,11,1))))
            .thenReturn(List.of(budget));

        BudgetService service=new BudgetService(budgets,categories,users,transactions,alerts);
        var summary=service.summary(userId,2026,11);

        assertThat(summary.categoryBudgets()).hasSize(1);
        assertThat(summary.categoryBudgets().getFirst().status()).isEqualTo("EXCEEDED");
        assertThat(summary.categoryBudgets().getFirst().utilizationPercentage()).isEqualTo("105.00");
        assertThat(summary.categoryBudgets().getFirst().remaining()).isEqualTo("-100.00");
    }

    @Test
    void handlesEmptyMonth() {
        UUID userId=UUID.randomUUID();
        when(transactions.spendingTotal(eq(userId),eq(LocalDate.of(2026,11,1)),eq(LocalDate.of(2026,12,1))))
            .thenReturn(BigDecimal.ZERO);
        when(budgets.findByUserIdAndMonth(eq(userId),eq(LocalDate.of(2026,11,1))))
            .thenReturn(List.of());
        when(budgets.findByUserIdAndMonthAndCategoryIsNull(eq(userId),eq(LocalDate.of(2026,11,1))))
            .thenReturn(Optional.empty());

        var summary=new BudgetService(budgets,categories,users,transactions,alerts).summary(userId,2026,11);

        assertThat(summary.totalSpending()).isEqualTo("0.00");
        assertThat(summary.overallBudgetLimit()).isEqualTo("0.00");
        assertThat(summary.overallBudgetUtilization()).isEqualTo("0.00");
    }
}

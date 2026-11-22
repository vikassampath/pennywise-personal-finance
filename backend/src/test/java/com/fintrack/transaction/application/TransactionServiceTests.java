package com.fintrack.transaction.application;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import com.fintrack.category.domain.Category;
import com.fintrack.category.infrastructure.CategoryRepository;
import com.fintrack.transaction.api.TransactionDtos.*;
import com.fintrack.transaction.infrastructure.TransactionRepository;
import com.fintrack.transaction.domain.Transaction;
import com.fintrack.user.domain.AppUser;
import com.fintrack.user.infrastructure.AppUserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.context.ApplicationEventPublisher;
import com.fintrack.budget.application.BudgetService;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTests {
    @Mock TransactionRepository transactions;
    @Mock CategoryRepository categories;
    @Mock AppUserRepository users;
    @Mock ApplicationEventPublisher events;
    @Mock BudgetService budgets;

    @Test
    void rejectsZeroAmount() {
        UUID userId=UUID.randomUUID();
        AppUser user=new AppUser("test@example.com","hash","Test");
        Category category=new Category(user,"Food",Category.Type.EXPENSE,"#123456","circle");
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(categories.findByIdAndUserId(category.getId(),userId)).thenReturn(Optional.of(category));
        TransactionService service=new TransactionService(transactions,categories,users,events,budgets);
        CreateTransactionRequest request=new CreateTransactionRequest(Transaction.Type.EXPENSE,
            BigDecimal.ZERO,category.getId(),"Test",null,LocalDate.now());
        assertThatThrownBy(() -> service.create(userId,request)).isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void rejectsAnotherUsersCategory() {
        UUID userId=UUID.randomUUID();
        UUID categoryId=UUID.randomUUID();
        AppUser user=new AppUser("test@example.com","hash","Test");
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(categories.findByIdAndUserId(categoryId,userId)).thenReturn(Optional.empty());
        TransactionService service=new TransactionService(transactions,categories,users,events,budgets);
        CreateTransactionRequest request=new CreateTransactionRequest(Transaction.Type.EXPENSE,
            new BigDecimal("10.00"),categoryId,"Test",null,LocalDate.now());
        assertThatThrownBy(() -> service.create(userId,request))
            .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("404");
    }

    @Test
    void expenseCreationEvaluatesBudgetsWhileIncomeDoesNot() {
        UUID userId=UUID.randomUUID();
        AppUser user=new AppUser("test@example.com","hash","Test");
        Category expense=new Category(user,"Food",Category.Type.EXPENSE,"#123456","circle");
        Category income=new Category(user,"Salary",Category.Type.INCOME,"#123456","circle");
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(categories.findByIdAndUserId(expense.getId(),userId)).thenReturn(Optional.of(expense));
        when(categories.findByIdAndUserId(income.getId(),userId)).thenReturn(Optional.of(income));
        when(transactions.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        TransactionService service=new TransactionService(transactions,categories,users,events,budgets);
        LocalDate date=LocalDate.of(2026,11,22);

        service.createEntity(userId,new CreateTransactionRequest(Transaction.Type.EXPENSE,
            new BigDecimal("100.00"),expense.getId(),"Expense",null,date));
        verify(budgets).evaluatePeriod(userId,date.withDayOfMonth(1));
        verify(events).publishEvent(any(com.fintrack.budget.application.BudgetPeriodChangedEvent.class));

        service.createEntity(userId,new CreateTransactionRequest(Transaction.Type.INCOME,
            new BigDecimal("100.00"),income.getId(),"Income",null,date));
        verifyNoMoreInteractions(budgets);
    }
}

package com.fintrack.recurring.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fintrack.category.domain.Category;
import com.fintrack.category.infrastructure.CategoryRepository;
import com.fintrack.recurring.domain.*;
import com.fintrack.recurring.infrastructure.*;
import com.fintrack.transaction.application.TransactionService;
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
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class RecurringTransactionServiceTests {
    @Mock RecurringTransactionRepository definitions;
    @Mock RecurringOccurrenceRepository occurrences;
    @Mock CategoryRepository categories;
    @Mock AppUserRepository users;
    @Mock TransactionService transactions;

    private RecurringTransaction recurring(AppUser user, Category category,
        RecurringTransaction.Frequency frequency, int interval, LocalDate start) {
        return new RecurringTransaction(user,category,"Monthly rent","",
            new BigDecimal("1000"),Transaction.Type.EXPENSE,frequency,interval,start,null);
    }

    @Test
    void calculatesDailyWeeklyMonthlyAndYearlyIntervals() {
        AppUser user=new AppUser("owner@example.com","hash","Owner");
        Category category=new Category(user,"Housing",Category.Type.EXPENSE,"#123456","circle");
        var daily=recurring(user,category,RecurringTransaction.Frequency.DAILY,3,LocalDate.of(2026,1,1));
        var weekly=recurring(user,category,RecurringTransaction.Frequency.WEEKLY,2,LocalDate.of(2026,1,1));
        var monthly=recurring(user,category,RecurringTransaction.Frequency.MONTHLY,2,LocalDate.of(2026,1,15));
        var yearly=recurring(user,category,RecurringTransaction.Frequency.YEARLY,1,LocalDate.of(2024,2,29));

        assertThat(RecurringTransactionService.nextDate(daily,LocalDate.of(2026,1,1))).isEqualTo(LocalDate.of(2026,1,4));
        assertThat(RecurringTransactionService.nextDate(weekly,LocalDate.of(2026,1,1))).isEqualTo(LocalDate.of(2026,1,15));
        assertThat(RecurringTransactionService.nextDate(monthly,LocalDate.of(2026,1,15))).isEqualTo(LocalDate.of(2026,3,15));
        assertThat(RecurringTransactionService.nextDate(yearly,LocalDate.of(2024,2,29))).isEqualTo(LocalDate.of(2025,2,28));
    }

    @Test
    void maintainsJanuary31MonthEndThroughLaterMonths() {
        AppUser user=new AppUser("owner@example.com","hash","Owner");
        Category category=new Category(user,"Housing",Category.Type.EXPENSE,"#123456","circle");
        var monthly=recurring(user,category,RecurringTransaction.Frequency.MONTHLY,1,LocalDate.of(2026,1,31));

        assertThat(RecurringTransactionService.nextDate(monthly,LocalDate.of(2026,1,31))).isEqualTo(LocalDate.of(2026,2,28));
        assertThat(RecurringTransactionService.nextDate(monthly,LocalDate.of(2026,2,28))).isEqualTo(LocalDate.of(2026,3,31));
    }

    @Test
    void catchUpCreatesTransactionsAndUpdatesNextDate() {
        AppUser user=new AppUser("owner@example.com","hash","Owner");
        Category category=new Category(user,"Housing",Category.Type.EXPENSE,"#123456","circle");
        var recurring=recurring(user,category,RecurringTransaction.Frequency.MONTHLY,1,LocalDate.of(2026,1,31));
        UUID userId=user.getId(); UUID id=recurring.getId();
        when(definitions.findForUpdate(id,userId)).thenReturn(Optional.of(recurring));
        when(occurrences.existsByRecurringTransactionIdAndScheduledDate(eq(id),any(LocalDate.class))).thenReturn(false);
        when(transactions.createEntity(eq(userId),any())).thenAnswer(invocation ->
            new Transaction(user,category,Transaction.Type.EXPENSE,new BigDecimal("1000"),"Monthly rent","",invocation.getArgument(1,com.fintrack.transaction.api.TransactionDtos.CreateTransactionRequest.class).transactionDate()));
        var service=new RecurringTransactionService(definitions,occurrences,categories,users,transactions);

        service.process(userId,id,LocalDate.of(2026,3,31));

        verify(transactions,times(3)).createEntity(eq(userId),any());
        verify(occurrences,times(3)).save(any());
        assertThat(recurring.getNextExecutionDate()).isEqualTo(LocalDate.of(2026,4,30));
    }

    @Test
    void duplicateOccurrenceDoesNotCreateAnotherTransaction() {
        AppUser user=new AppUser("owner@example.com","hash","Owner");
        Category category=new Category(user,"Housing",Category.Type.EXPENSE,"#123456","circle");
        var recurring=recurring(user,category,RecurringTransaction.Frequency.DAILY,1,LocalDate.of(2026,11,22));
        UUID userId=user.getId(); UUID id=recurring.getId();
        when(definitions.findForUpdate(id,userId)).thenReturn(Optional.of(recurring));
        when(occurrences.existsByRecurringTransactionIdAndScheduledDate(id,LocalDate.of(2026,11,22))).thenReturn(true);
        var service=new RecurringTransactionService(definitions,occurrences,categories,users,transactions);

        service.process(userId,id,LocalDate.of(2026,11,22));

        verify(transactions,never()).createEntity(any(),any());
        assertThat(recurring.getNextExecutionDate()).isEqualTo(LocalDate.of(2026,11,23));
    }

    @Test
    void endDatePreventsExecutionAndPausesDefinition() {
        AppUser user=new AppUser("owner@example.com","hash","Owner");
        Category category=new Category(user,"Housing",Category.Type.EXPENSE,"#123456","circle");
        var recurring=new RecurringTransaction(user,category,"Rent","",new BigDecimal("1000"),Transaction.Type.EXPENSE,
            RecurringTransaction.Frequency.MONTHLY,1,LocalDate.of(2026,11,1),LocalDate.of(2026,11,30));
        UUID userId=user.getId(); UUID id=recurring.getId();
        recurring.scheduleNext(LocalDate.of(2026,12,1));
        when(definitions.findForUpdate(id,userId)).thenReturn(Optional.of(recurring));
        var service=new RecurringTransactionService(definitions,occurrences,categories,users,transactions);

        service.process(userId,id,LocalDate.of(2026,12,31));

        verify(transactions,never()).createEntity(any(),any());
        assertThat(recurring.isActive()).isFalse();
    }

    @Test
    void deleteRejectsDefinitionWithExecutionHistory() {
        AppUser user=new AppUser("owner@example.com","hash","Owner");
        Category category=new Category(user,"Housing",Category.Type.EXPENSE,"#123456","circle");
        var recurring=recurring(user,category,RecurringTransaction.Frequency.MONTHLY,1,LocalDate.of(2026,11,1));
        UUID userId=user.getId(); UUID id=recurring.getId();
        when(definitions.findByIdAndUserId(id,userId)).thenReturn(Optional.of(recurring));
        when(occurrences.existsByRecurringTransactionId(id)).thenReturn(true);
        var service=new RecurringTransactionService(definitions,occurrences,categories,users,transactions);

        assertThatThrownBy(() -> service.delete(userId,id))
            .isInstanceOf(ResponseStatusException.class)
            .extracting("statusCode").isEqualTo(HttpStatus.CONFLICT);
        verify(definitions,never()).delete(any());
    }
}

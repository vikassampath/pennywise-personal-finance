package com.fintrack.savings.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.fintrack.savings.api.SavingsDtos.*;
import com.fintrack.savings.domain.*;
import com.fintrack.savings.infrastructure.*;
import com.fintrack.user.domain.AppUser;
import com.fintrack.user.infrastructure.AppUserRepository;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class SavingsGoalServiceTests {
    @Mock SavingsGoalRepository goals;
    @Mock SavingsContributionRepository contributions;
    @Mock AppUserRepository users;

    @Test
    void completesOnTargetAndReopensAfterWithdrawal() {
        UUID userId=UUID.randomUUID(); UUID goalId=UUID.randomUUID();
        AppUser user=new AppUser("owner@example.com","hash","Owner");
        SavingsGoal goal=new SavingsGoal(user,"Emergency","",new BigDecimal("1000"),null);
        when(goals.findForUpdate(goalId,userId)).thenReturn(Optional.of(goal));
        when(contributions.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        var service=new SavingsGoalService(goals,contributions,users);

        service.contribute(userId,goalId,new ContributionRequest(new BigDecimal("1000"),"target"),SavingsContribution.Type.ADD);
        assertThat(goal.getStatus()).isEqualTo(SavingsGoal.Status.COMPLETED);
        service.contribute(userId,goalId,new ContributionRequest(new BigDecimal("100"),"need"),SavingsContribution.Type.WITHDRAW);
        assertThat(goal.getCurrentAmount()).isEqualByComparingTo("900.00");
        assertThat(goal.getStatus()).isEqualTo(SavingsGoal.Status.ACTIVE);
    }

    @Test
    void rejectsWithdrawalBeyondBalance() {
        UUID userId=UUID.randomUUID(); UUID goalId=UUID.randomUUID();
        AppUser user=new AppUser("owner@example.com","hash","Owner");
        SavingsGoal goal=new SavingsGoal(user,"Emergency",null,new BigDecimal("1000"),null);
        when(goals.findForUpdate(goalId,userId)).thenReturn(Optional.of(goal));
        var service=new SavingsGoalService(goals,contributions,users);

        assertThatThrownBy(() -> service.contribute(userId,goalId,
            new ContributionRequest(new BigDecimal("1"),null),SavingsContribution.Type.WITHDRAW))
            .isInstanceOf(ResponseStatusException.class)
            .extracting("statusCode").isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        verify(contributions,never()).save(any());
    }

    @Test
    void rejectsUpdateOwnedByAnotherUserAndRejectsLowerTarget() {
        UUID userId=UUID.randomUUID(); UUID goalId=UUID.randomUUID();
        AppUser user=new AppUser("owner@example.com","hash","Owner");
        SavingsGoal goal=new SavingsGoal(user,"Emergency","",new BigDecimal("1000"),null);
        goal.apply(new BigDecimal("500"),true);
        when(goals.findByIdAndUserId(goalId,userId)).thenReturn(Optional.of(goal));
        var service=new SavingsGoalService(goals,contributions,users);

        assertThatThrownBy(() -> service.update(userId,goalId,
            new GoalRequest("Emergency","",new BigDecimal("400"),null)))
            .isInstanceOf(ResponseStatusException.class)
            .extracting("statusCode").isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);

        UUID otherUser=UUID.randomUUID();
        reset(goals);
        when(goals.findByIdAndUserId(goalId,otherUser)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get(otherUser,goalId))
            .isInstanceOf(ResponseStatusException.class)
            .extracting("statusCode").isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void pauseResumeAndArchiveLifecycle() {
        UUID userId=UUID.randomUUID(); UUID goalId=UUID.randomUUID();
        AppUser user=new AppUser("owner@example.com","hash","Owner");
        SavingsGoal goal=new SavingsGoal(user,"Trip","",new BigDecimal("1000"),null);
        when(goals.findByIdAndUserId(goalId,userId)).thenReturn(Optional.of(goal));
        var service=new SavingsGoalService(goals,contributions,users);

        service.pause(userId,goalId);
        assertThat(goal.getStatus()).isEqualTo(SavingsGoal.Status.PAUSED);
        service.resume(userId,goalId);
        assertThat(goal.getStatus()).isEqualTo(SavingsGoal.Status.ACTIVE);
        service.archive(userId,goalId);
        assertThat(goal.getStatus()).isEqualTo(SavingsGoal.Status.ARCHIVED);
    }
}

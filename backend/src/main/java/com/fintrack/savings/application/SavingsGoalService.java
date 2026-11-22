package com.fintrack.savings.application;

import com.fintrack.savings.api.SavingsDtos.*;
import com.fintrack.savings.domain.*;
import com.fintrack.savings.infrastructure.*;
import com.fintrack.user.domain.AppUser;
import com.fintrack.user.infrastructure.AppUserRepository;
import java.math.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SavingsGoalService {
    private final SavingsGoalRepository goals; private final SavingsContributionRepository contributions; private final AppUserRepository users;
    public SavingsGoalService(SavingsGoalRepository goals, SavingsContributionRepository contributions, AppUserRepository users) {
        this.goals = goals; this.contributions = contributions; this.users = users;
    }
    @Transactional public GoalResponse create(UUID userId, GoalRequest request) {
        AppUser user = users.findById(userId).orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "Invalid session"));
        return response(goals.save(new SavingsGoal(user, request.name().trim(), request.description(),
            money(request.targetAmount()), request.targetDate())));
    }
    @Transactional(readOnly=true) public List<GoalResponse> list(UUID userId) {
        return goals.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::response).toList();
    }
    @Transactional(readOnly=true) public GoalResponse get(UUID userId, UUID id) { return response(find(userId, id)); }
    @Transactional public GoalResponse update(UUID userId, UUID id, GoalRequest request) {
        SavingsGoal goal = find(userId, id);
        if (goal.getStatus() == SavingsGoal.Status.ARCHIVED) throw error(HttpStatus.CONFLICT, "Archived goal cannot be updated");
        BigDecimal target=money(request.targetAmount());
        if (target.compareTo(goal.getCurrentAmount()) < 0)
            throw error(HttpStatus.UNPROCESSABLE_ENTITY, "Target amount cannot be below the current savings");
        goal.update(request.name().trim(), request.description(), target, request.targetDate());
        return response(goal);
    }
    @Transactional public GoalResponse pause(UUID userId, UUID id) { SavingsGoal g=find(userId,id); g.pause(); return response(g); }
    @Transactional public GoalResponse resume(UUID userId, UUID id) { SavingsGoal g=find(userId,id); g.resume(); return response(g); }
    @Transactional public GoalResponse archive(UUID userId, UUID id) { SavingsGoal g=find(userId,id); g.archive(); return response(g); }
    @Transactional public void delete(UUID userId, UUID id) {
        SavingsGoal g=find(userId,id);
        if (contributions.existsByGoalId(id)) throw error(HttpStatus.CONFLICT, "Goal with contribution history cannot be deleted");
        goals.delete(g);
    }
    @Transactional public GoalResponse contribute(UUID userId, UUID id, ContributionRequest request, SavingsContribution.Type type) {
        SavingsGoal goal = goals.findForUpdate(id, userId).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Savings goal not found"));
        if (goal.getStatus() == SavingsGoal.Status.ARCHIVED) throw error(HttpStatus.CONFLICT, "Archived goal cannot receive contributions");
        if (type == SavingsContribution.Type.ADD && goal.getStatus() == SavingsGoal.Status.COMPLETED)
            throw error(HttpStatus.CONFLICT, "Completed goal cannot receive contributions");
        BigDecimal amount = money(request.amount());
        if (type == SavingsContribution.Type.WITHDRAW && amount.compareTo(goal.getCurrentAmount()) > 0)
            throw error(HttpStatus.UNPROCESSABLE_ENTITY, "Withdrawal exceeds available savings");
        goal.apply(amount, type == SavingsContribution.Type.ADD);
        contributions.save(new SavingsContribution(goal, type, amount, request.note()));
        return response(goal);
    }
    @Transactional(readOnly=true) public ContributionPage history(UUID userId, UUID id, int page, int size) {
        find(userId,id); Page<SavingsContribution> result=contributions.findByGoalIdOrderByCreatedAtDesc(id, PageRequest.of(Math.max(0,page), Math.min(Math.max(1,size),100)));
        return new ContributionPage(result.getContent().stream().map(c -> new ContributionResponse(c.getId(),c.getType(),money(c.getAmount()).toPlainString(),c.getNote(),c.getCreatedAt())).toList(),
            result.getNumber(),result.getSize(),result.getTotalElements(),result.getTotalPages());
    }
    private SavingsGoal find(UUID userId, UUID id) { return goals.findByIdAndUserId(id,userId).orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Savings goal not found")); }
    private GoalResponse response(SavingsGoal g) { return new GoalResponse(g.getId(),g.getName(),g.getDescription(),money(g.getTargetAmount()).toPlainString(),money(g.getCurrentAmount()).toPlainString(),g.getTargetDate(),g.getStatus()); }
    private static BigDecimal money(BigDecimal value) { return value.setScale(2,RoundingMode.HALF_UP); }
    private static ResponseStatusException error(HttpStatus status, String message) { return new ResponseStatusException(status,message); }
}

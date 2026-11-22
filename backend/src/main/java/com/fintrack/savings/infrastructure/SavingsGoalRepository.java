package com.fintrack.savings.infrastructure;

import com.fintrack.savings.domain.SavingsGoal;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, UUID> {
    Optional<SavingsGoal> findByIdAndUserId(UUID id, UUID userId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from SavingsGoal g where g.id = :id and g.user.id = :userId")
    Optional<SavingsGoal> findForUpdate(@Param("id") UUID id, @Param("userId") UUID userId);
    List<SavingsGoal> findByUserIdOrderByCreatedAtDesc(UUID userId);
}

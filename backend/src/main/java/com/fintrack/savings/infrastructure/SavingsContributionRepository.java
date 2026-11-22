package com.fintrack.savings.infrastructure;

import com.fintrack.savings.domain.SavingsContribution;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavingsContributionRepository extends JpaRepository<SavingsContribution, UUID> {
    Page<SavingsContribution> findByGoalIdOrderByCreatedAtDesc(UUID goalId, Pageable pageable);
    boolean existsByGoalId(UUID goalId);
}

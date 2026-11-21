package com.fintrack.notification.infrastructure;

import com.fintrack.notification.domain.BudgetAlert;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BudgetAlertRepository extends JpaRepository<BudgetAlert,UUID> {
    @Query("select a from BudgetAlert a where a.user.id=:userId")
    Page<BudgetAlert> findByUserId(@Param("userId") UUID userId,Pageable pageable);
    @Query("select a from BudgetAlert a where a.user.id=:userId and a.read=false")
    Page<BudgetAlert> findByUserIdAndReadFalse(@Param("userId") UUID userId,Pageable pageable);
    @Query("select a from BudgetAlert a where a.id=:id and a.user.id=:userId")
    Optional<BudgetAlert> findByIdAndUserId(@Param("id") UUID id,@Param("userId") UUID userId);
    @Query("select count(a)>0 from BudgetAlert a where a.budget.id=:budgetId and a.type=:type")
    boolean existsByBudgetIdAndType(@Param("budgetId") UUID budgetId,@Param("type") BudgetAlert.Type type);
}

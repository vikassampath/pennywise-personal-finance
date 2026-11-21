package com.fintrack.budget.infrastructure;

import com.fintrack.budget.domain.Budget;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BudgetRepository extends JpaRepository<Budget,UUID> {
    Optional<Budget> findByIdAndUserId(UUID id,UUID userId);
    List<Budget> findByUserIdAndMonth(UUID userId,LocalDate month);
    List<Budget> findByUserId(UUID userId);
    Optional<Budget> findByUserIdAndMonthAndCategoryIsNull(UUID userId,LocalDate month);
    Optional<Budget> findByUserIdAndMonthAndCategoryId(UUID userId,LocalDate month,UUID categoryId);
}

package com.fintrack.category.infrastructure;

import com.fintrack.category.domain.Category;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
    Optional<Category> findByIdAndUserId(UUID id, UUID userId);
    List<Category> findByUserIdAndTypeAndActiveTrue(UUID userId, Category.Type type);
    List<Category> findByUserId(UUID userId);
    boolean existsByUserIdAndTypeAndNameIgnoreCase(UUID userId, Category.Type type, String name);
    boolean existsByIdAndUserId(UUID id, UUID userId);
}

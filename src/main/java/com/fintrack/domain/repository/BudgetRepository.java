package com.fintrack.domain.repository;

import com.fintrack.domain.model.Budget;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BudgetRepository {
    Budget save(Budget budget);
    Optional<Budget> findByIdAndUserId(UUID id, UUID userId);
    List<Budget> findByUserIdAndMonthAndYear(UUID userId, int month, int year);
    Optional<Budget> findByUserIdAndCategoryIdAndMonthAndYear(UUID userId, UUID categoryId, int month, int year);
    boolean existsByUserIdAndCategoryIdAndMonthAndYear(UUID userId, UUID categoryId, int month, int year);
    void deleteByIdAndUserId(UUID id, UUID userId);
}
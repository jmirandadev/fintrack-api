package com.fintrack.infrastructure.persistence.repository;

import com.fintrack.infrastructure.persistence.entity.BudgetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaBudgetRepository extends JpaRepository<BudgetEntity, UUID> {

    Optional<BudgetEntity> findByIdAndUserId(UUID id, UUID userId);

    List<BudgetEntity> findByUserIdAndMonthAndYear(UUID userId, int month, int year);

    Optional<BudgetEntity> findByUserIdAndCategoryIdAndMonthAndYear(
            UUID userId, UUID categoryId, int month, int year);

    boolean existsByUserIdAndCategoryIdAndMonthAndYear(
            UUID userId, UUID categoryId, int month, int year);

    void deleteByIdAndUserId(UUID id, UUID userId);
}
package com.fintrack.infrastructure.persistence.repository;

import com.fintrack.infrastructure.persistence.entity.ExpenseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaExpenseRepository extends JpaRepository<ExpenseEntity, UUID> {

        Optional<ExpenseEntity> findByIdAndUserId(UUID id, UUID userId);

        List<ExpenseEntity> findByUserIdOrderByExpenseDateDesc(UUID userId);

        List<ExpenseEntity> findByUserIdAndExpenseDateBetweenOrderByExpenseDateDesc(
                        UUID userId, LocalDate from, LocalDate to);

        List<ExpenseEntity> findByUserIdAndCategoryIdOrderByExpenseDateDesc(
                        UUID userId, UUID categoryId);

        void deleteByIdAndUserId(UUID id, UUID userId);

        @Query("SELECT COALESCE(SUM(e.amount), 0) FROM ExpenseEntity e " +
                        "WHERE e.userId = :userId " +
                        "AND e.category.id = :categoryId " +
                        "AND EXTRACT(MONTH FROM e.expenseDate) = :month " +
                        "AND EXTRACT(YEAR FROM e.expenseDate) = :year")
        BigDecimal sumByUserIdAndCategoryIdAndMonthAndYear(
                        @Param("userId") UUID userId,
                        @Param("categoryId") UUID categoryId,
                        @Param("month") int month,
                        @Param("year") int year);

        @Query("SELECT COALESCE(SUM(e.amount), 0) FROM ExpenseEntity e " +
                        "WHERE e.userId = :userId " +
                        "AND EXTRACT(MONTH FROM e.expenseDate) = :month " +
                        "AND EXTRACT(YEAR FROM e.expenseDate) = :year")
        BigDecimal sumByUserIdAndMonthAndYear(
                        @Param("userId") UUID userId,
                        @Param("month") int month,
                        @Param("year") int year);

        @Query("SELECT e.category.id, COALESCE(SUM(e.amount), 0) FROM ExpenseEntity e " +
                        "WHERE e.userId = :userId " +
                        "AND EXTRACT(MONTH FROM e.expenseDate) = :month " +
                        "AND EXTRACT(YEAR FROM e.expenseDate) = :year " +
                        "GROUP BY e.category.id")
        List<Object[]> sumByCategoryAndMonthAndYear(
                        @Param("userId") UUID userId,
                        @Param("month") int month,
                        @Param("year") int year);

        @Query("SELECT e.paymentMethod.id, COALESCE(SUM(e.amount), 0) FROM ExpenseEntity e " +
                        "WHERE e.userId = :userId " +
                        "AND EXTRACT(MONTH FROM e.expenseDate) = :month " +
                        "AND EXTRACT(YEAR FROM e.expenseDate) = :year " +
                        "GROUP BY e.paymentMethod.id")
        List<Object[]> sumByPaymentMethodAndMonthAndYear(
                        @Param("userId") UUID userId,
                        @Param("month") int month,
                        @Param("year") int year);
}
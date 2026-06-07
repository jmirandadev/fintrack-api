package com.fintrack.domain.repository;

import com.fintrack.domain.model.Expense;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExpenseRepository {
    Expense save(Expense expense);

    Optional<Expense> findByIdAndUserId(UUID id, UUID userId);

    List<Expense> findByUserId(UUID userId);

    List<Expense> findByUserIdAndDateBetween(UUID userId, LocalDate from, LocalDate to);

    List<Expense> findByUserIdAndCategoryId(UUID userId, UUID categoryId);

    List<Object[]> sumByCategoryAndMonthAndYear(UUID userId, int month, int year);

    List<Object[]> sumByPaymentMethodAndMonthAndYear(UUID userId, int month, int year);

    BigDecimal sumByUserIdAndCategoryIdAndMonthAndYear(UUID userId, UUID categoryId, int month, int year);

    BigDecimal sumByUserIdAndMonthAndYear(UUID userId, int month, int year);

    void deleteByIdAndUserId(UUID id, UUID userId);
}
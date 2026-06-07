package com.fintrack.domain.repository;

import com.fintrack.domain.model.Income;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IncomeRepository {
    Income save(Income income);
    Optional<Income> findByIdAndUserId(UUID id, UUID userId);
    List<Income> findByUserId(UUID userId);
    List<Income> findByUserIdAndDateBetween(UUID userId, LocalDate from, LocalDate to);
    BigDecimal sumByUserIdAndMonthAndYear(UUID userId, int month, int year);
    void deleteByIdAndUserId(UUID id, UUID userId);
}
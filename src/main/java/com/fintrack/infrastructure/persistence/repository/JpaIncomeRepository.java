package com.fintrack.infrastructure.persistence.repository;

import com.fintrack.infrastructure.persistence.entity.IncomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaIncomeRepository extends JpaRepository<IncomeEntity, UUID> {

        Optional<IncomeEntity> findByIdAndUserId(UUID id, UUID userId);

        List<IncomeEntity> findByUserIdOrderByIncomeDateDesc(UUID userId);

        List<IncomeEntity> findByUserIdAndIncomeDateBetweenOrderByIncomeDateDesc(
                        UUID userId, LocalDate from, LocalDate to);

        void deleteByIdAndUserId(UUID id, UUID userId);

        @Query("SELECT COALESCE(SUM(i.amount), 0) FROM IncomeEntity i " +
                        "WHERE i.userId = :userId " +
                        "AND EXTRACT(MONTH FROM i.incomeDate) = :month " +
                        "AND EXTRACT(YEAR FROM i.incomeDate) = :year")
        BigDecimal sumByUserIdAndMonthAndYear(
                        @Param("userId") UUID userId,
                        @Param("month") int month,
                        @Param("year") int year);
}
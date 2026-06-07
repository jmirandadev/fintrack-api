package com.fintrack.infrastructure.persistence.repository;

import com.fintrack.infrastructure.persistence.entity.PaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface JpaPaymentMethodRepository extends JpaRepository<PaymentMethodEntity, UUID> {

    List<PaymentMethodEntity> findByUserId(UUID userId);

    // Retorna globales + las del usuario
    @Query("SELECT p FROM PaymentMethodEntity p WHERE p.isActive = true AND (p.userId IS NULL OR p.userId = :userId)")
    List<PaymentMethodEntity> findAvailableForUser(@Param("userId") UUID userId);
}
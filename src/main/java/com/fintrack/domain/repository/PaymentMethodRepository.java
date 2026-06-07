package com.fintrack.domain.repository;

import com.fintrack.domain.model.PaymentMethod;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentMethodRepository {
    PaymentMethod save(PaymentMethod paymentMethod);
    Optional<PaymentMethod> findById(UUID id);
    List<PaymentMethod> findAvailableForUser(UUID userId);
    List<PaymentMethod> findByUserId(UUID userId);
    void deleteByIdAndUserId(UUID id, UUID userId);
}
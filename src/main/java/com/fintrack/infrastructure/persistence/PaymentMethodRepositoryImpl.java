package com.fintrack.infrastructure.persistence;

import com.fintrack.domain.model.PaymentMethod;
import com.fintrack.domain.repository.PaymentMethodRepository;
import com.fintrack.infrastructure.persistence.mapper.PaymentMethodPersistenceMapper;
import com.fintrack.infrastructure.persistence.repository.JpaPaymentMethodRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class PaymentMethodRepositoryImpl implements PaymentMethodRepository {

    private final JpaPaymentMethodRepository jpaPaymentMethodRepository;
    private final PaymentMethodPersistenceMapper mapper;

    public PaymentMethodRepositoryImpl(JpaPaymentMethodRepository jpaPaymentMethodRepository,
                                        PaymentMethodPersistenceMapper mapper) {
        this.jpaPaymentMethodRepository = jpaPaymentMethodRepository;
        this.mapper = mapper;
    }

    @Override
    public PaymentMethod save(PaymentMethod paymentMethod) {
        return mapper.toDomain(jpaPaymentMethodRepository.save(mapper.toEntity(paymentMethod)));
    }

    @Override
    public Optional<PaymentMethod> findById(UUID id) {
        return jpaPaymentMethodRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<PaymentMethod> findAvailableForUser(UUID userId) {
        return jpaPaymentMethodRepository.findAvailableForUser(userId)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<PaymentMethod> findByUserId(UUID userId) {
        return jpaPaymentMethodRepository.findByUserId(userId)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteByIdAndUserId(UUID id, UUID userId) {
        jpaPaymentMethodRepository.deleteById(id);
    }
}
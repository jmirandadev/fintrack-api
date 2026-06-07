package com.fintrack.application.service;

import com.fintrack.application.dto.request.PaymentMethodRequest;
import com.fintrack.application.dto.response.PaymentMethodResponse;
import com.fintrack.domain.exception.AccessDeniedException;
import com.fintrack.domain.exception.ResourceNotFoundException;
import com.fintrack.domain.model.PaymentMethod;
import com.fintrack.domain.repository.PaymentMethodRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentMethodService {

    private final PaymentMethodRepository paymentMethodRepository;

    public PaymentMethodService(PaymentMethodRepository paymentMethodRepository) {
        this.paymentMethodRepository = paymentMethodRepository;
    }

    public List<PaymentMethodResponse> findAllForUser(UUID userId) {
        return paymentMethodRepository.findAvailableForUser(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public PaymentMethodResponse create(UUID userId, PaymentMethodRequest request) {
        PaymentMethod pm = new PaymentMethod();
        pm.setUserId(userId);
        pm.setName(request.getName());
        pm.setType(PaymentMethod.PaymentType.valueOf(request.getType()));
        pm.setActive(true);
        pm.setCreatedAt(LocalDateTime.now());

        return toResponse(paymentMethodRepository.save(pm));
    }

    public PaymentMethodResponse update(UUID userId, UUID pmId,
                                         PaymentMethodRequest request) {
        PaymentMethod pm = paymentMethodRepository.findById(pmId)
                .orElseThrow(() -> new ResourceNotFoundException("Método de pago", pmId));

        if (pm.isGlobal()) {
            throw new AccessDeniedException("No puedes editar un método de pago global");
        }
        if (!pm.getUserId().equals(userId)) {
            throw new AccessDeniedException();
        }

        pm.setName(request.getName());
        pm.setType(PaymentMethod.PaymentType.valueOf(request.getType()));

        return toResponse(paymentMethodRepository.save(pm));
    }

    public void delete(UUID userId, UUID pmId) {
        PaymentMethod pm = paymentMethodRepository.findById(pmId)
                .orElseThrow(() -> new ResourceNotFoundException("Método de pago", pmId));

        if (pm.isGlobal()) {
            throw new AccessDeniedException("No puedes eliminar un método de pago global");
        }
        if (!pm.getUserId().equals(userId)) {
            throw new AccessDeniedException();
        }

        paymentMethodRepository.deleteByIdAndUserId(pmId, userId);
    }

    private PaymentMethodResponse toResponse(PaymentMethod pm) {
        PaymentMethodResponse response = new PaymentMethodResponse();
        response.setId(pm.getId());
        response.setName(pm.getName());
        response.setType(pm.getType().name());
        response.setGlobal(pm.isGlobal());
        return response;
    }
}
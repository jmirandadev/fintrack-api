package com.fintrack.web.controller;

import com.fintrack.application.dto.request.PaymentMethodRequest;
import com.fintrack.application.dto.response.PaymentMethodResponse;
import com.fintrack.application.service.PaymentMethodService;
import com.fintrack.infrastructure.persistence.repository.JpaUserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payment-methods")
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;
    private final JpaUserRepository jpaUserRepository;

    public PaymentMethodController(PaymentMethodService paymentMethodService,
                                    JpaUserRepository jpaUserRepository) {
        this.paymentMethodService = paymentMethodService;
        this.jpaUserRepository = jpaUserRepository;
    }

    @GetMapping
    public ResponseEntity<List<PaymentMethodResponse>> findAll(
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(paymentMethodService.findAllForUser(userId));
    }

    @PostMapping
    public ResponseEntity<PaymentMethodResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody PaymentMethodRequest request) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentMethodService.create(userId, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaymentMethodResponse> update(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody PaymentMethodRequest request) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(paymentMethodService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        UUID userId = getUserId(userDetails);
        paymentMethodService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }

    private UUID getUserId(UserDetails userDetails) {
        return jpaUserRepository.findByEmail(userDetails.getUsername())
                .orElseThrow().getId();
    }
}
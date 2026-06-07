package com.fintrack.web.controller;

import com.fintrack.application.dto.request.ExpenseRequest;
import com.fintrack.application.dto.response.ExpenseResponse;
import com.fintrack.application.service.ExpenseService;
import com.fintrack.infrastructure.persistence.repository.JpaUserRepository;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final JpaUserRepository jpaUserRepository;

    public ExpenseController(ExpenseService expenseService,
                              JpaUserRepository jpaUserRepository) {
        this.expenseService = expenseService;
        this.jpaUserRepository = jpaUserRepository;
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ExpenseRequest request) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.create(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> findAll(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(expenseService.findAll(userId, from, to));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponse> findById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(expenseService.findById(userId, id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> update(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody ExpenseRequest request) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(expenseService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        UUID userId = getUserId(userDetails);
        expenseService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }

    // Obtiene el UUID del usuario autenticado desde el token JWT
    private UUID getUserId(UserDetails userDetails) {
        return jpaUserRepository.findByEmail(userDetails.getUsername())
                .orElseThrow().getId();
    }
}
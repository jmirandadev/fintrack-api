package com.fintrack.web.controller;

import com.fintrack.application.dto.request.BudgetRequest;
import com.fintrack.application.dto.response.BudgetResponse;
import com.fintrack.application.service.BudgetService;
import com.fintrack.infrastructure.persistence.repository.JpaUserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/budgets")
public class BudgetController {

    private final BudgetService budgetService;
    private final JpaUserRepository jpaUserRepository;

    public BudgetController(BudgetService budgetService,
                             JpaUserRepository jpaUserRepository) {
        this.budgetService = budgetService;
        this.jpaUserRepository = jpaUserRepository;
    }

    @PostMapping
    public ResponseEntity<BudgetResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody BudgetRequest request) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(budgetService.create(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<BudgetResponse>> findByMonthAndYear(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int month,
            @RequestParam(defaultValue = "0") int year) {
        UUID userId = getUserId(userDetails);

        // Si no se pasan parámetros usa el mes y año actual
        if (month == 0 || year == 0) {
            LocalDate now = LocalDate.now();
            month = now.getMonthValue();
            year = now.getYear();
        }

        return ResponseEntity.ok(budgetService.findByMonthAndYear(userId, month, year));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BudgetResponse> update(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody BudgetRequest request) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(budgetService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        UUID userId = getUserId(userDetails);
        budgetService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }

    private UUID getUserId(UserDetails userDetails) {
        return jpaUserRepository.findByEmail(userDetails.getUsername())
                .orElseThrow().getId();
    }
}
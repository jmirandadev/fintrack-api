package com.fintrack.web.controller;

import com.fintrack.application.dto.request.IncomeRequest;
import com.fintrack.application.dto.response.IncomeResponse;
import com.fintrack.application.service.IncomeService;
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
@RequestMapping("/api/v1/incomes")
public class IncomeController {

    private final IncomeService incomeService;
    private final JpaUserRepository jpaUserRepository;

    public IncomeController(IncomeService incomeService,
                             JpaUserRepository jpaUserRepository) {
        this.incomeService = incomeService;
        this.jpaUserRepository = jpaUserRepository;
    }

    @PostMapping
    public ResponseEntity<IncomeResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody IncomeRequest request) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(incomeService.create(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<IncomeResponse>> findAll(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(incomeService.findAll(userId, from, to));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncomeResponse> findById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(incomeService.findById(userId, id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncomeResponse> update(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody IncomeRequest request) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(incomeService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        UUID userId = getUserId(userDetails);
        incomeService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }

    private UUID getUserId(UserDetails userDetails) {
        return jpaUserRepository.findByEmail(userDetails.getUsername())
                .orElseThrow().getId();
    }
}
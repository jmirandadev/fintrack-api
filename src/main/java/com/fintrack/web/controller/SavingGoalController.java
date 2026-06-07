package com.fintrack.web.controller;

import com.fintrack.application.dto.request.SavingGoalRequest;
import com.fintrack.application.dto.response.SavingGoalResponse;
import com.fintrack.application.service.SavingGoalService;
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
@RequestMapping("/api/v1/saving-goals")
public class SavingGoalController {

    private final SavingGoalService savingGoalService;
    private final JpaUserRepository jpaUserRepository;

    public SavingGoalController(SavingGoalService savingGoalService,
                                 JpaUserRepository jpaUserRepository) {
        this.savingGoalService = savingGoalService;
        this.jpaUserRepository = jpaUserRepository;
    }

    @PostMapping
    public ResponseEntity<SavingGoalResponse> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody SavingGoalRequest request) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savingGoalService.create(userId, request));
    }

    @GetMapping
    public ResponseEntity<List<SavingGoalResponse>> findAll(
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(savingGoalService.findAll(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SavingGoalResponse> findById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(savingGoalService.findById(userId, id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SavingGoalResponse> update(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody SavingGoalRequest request) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(savingGoalService.update(userId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        UUID userId = getUserId(userDetails);
        savingGoalService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }

    private UUID getUserId(UserDetails userDetails) {
        return jpaUserRepository.findByEmail(userDetails.getUsername())
                .orElseThrow().getId();
    }
}
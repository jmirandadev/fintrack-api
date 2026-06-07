package com.fintrack.web.controller;

import com.fintrack.application.dto.response.DashboardResponse;
import com.fintrack.application.service.DashboardService;
import com.fintrack.infrastructure.persistence.repository.JpaUserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final JpaUserRepository jpaUserRepository;

    public DashboardController(DashboardService dashboardService,
                                JpaUserRepository jpaUserRepository) {
        this.dashboardService = dashboardService;
        this.jpaUserRepository = jpaUserRepository;
    }

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID userId = getUserId(userDetails);
        return ResponseEntity.ok(dashboardService.getDashboard(userId));
    }

    private UUID getUserId(UserDetails userDetails) {
        return jpaUserRepository.findByEmail(userDetails.getUsername())
                .orElseThrow().getId();
    }
}
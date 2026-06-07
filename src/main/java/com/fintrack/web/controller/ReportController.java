package com.fintrack.web.controller;

import com.fintrack.application.dto.response.ReportResponse;
import com.fintrack.application.service.ReportService;
import com.fintrack.infrastructure.persistence.repository.JpaUserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;
    private final JpaUserRepository jpaUserRepository;

    public ReportController(ReportService reportService,
                             JpaUserRepository jpaUserRepository) {
        this.reportService = reportService;
        this.jpaUserRepository = jpaUserRepository;
    }

    @GetMapping("/monthly")
    public ResponseEntity<ReportResponse> getMonthlyReport(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int month,
            @RequestParam(defaultValue = "0") int year) {

        UUID userId = getUserId(userDetails);

        if (month == 0 || year == 0) {
            LocalDate now = LocalDate.now();
            month = now.getMonthValue();
            year = now.getYear();
        }

        return ResponseEntity.ok(reportService.getMonthlyReport(userId, month, year));
    }

    private UUID getUserId(UserDetails userDetails) {
        return jpaUserRepository.findByEmail(userDetails.getUsername())
                .orElseThrow().getId();
    }
}
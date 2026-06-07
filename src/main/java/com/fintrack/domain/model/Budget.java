package com.fintrack.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Budget {

    private UUID id;
    private UUID userId;
    private UUID categoryId;
    private BigDecimal limitAmount;
    private String currency;
    private int month;
    private int year;
    private boolean alertSent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Budget() {}

    public Budget(UUID id, UUID userId, UUID categoryId, BigDecimal limitAmount,
                  String currency, int month, int year, boolean alertSent,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.limitAmount = limitAmount;
        this.currency = currency;
        this.month = month;
        this.year = year;
        this.alertSent = alertSent;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Métodos de negocio
    public boolean isExceeded(BigDecimal consumed) {
        return consumed.compareTo(limitAmount) >= 0;
    }

    public double getPercentageUsed(BigDecimal consumed) {
        if (limitAmount.compareTo(BigDecimal.ZERO) == 0) return 0;
        return consumed.multiply(BigDecimal.valueOf(100))
                       .divide(limitAmount, 2, java.math.RoundingMode.HALF_UP)
                       .doubleValue();
    }

    public BigDecimal getRemaining(BigDecimal consumed) {
        return limitAmount.subtract(consumed);
    }

    // Getters y Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }

    public BigDecimal getLimitAmount() { return limitAmount; }
    public void setLimitAmount(BigDecimal limitAmount) { this.limitAmount = limitAmount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public boolean isAlertSent() { return alertSent; }
    public void setAlertSent(boolean alertSent) { this.alertSent = alertSent; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
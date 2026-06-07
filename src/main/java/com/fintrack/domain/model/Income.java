package com.fintrack.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class Income {

    private UUID id;
    private UUID userId;
    private BigDecimal amount;
    private String currency;
    private IncomeSource sourceType;
    private LocalDate incomeDate;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum IncomeSource {
        SALARY, FREELANCE, INVESTMENT, BUSINESS, GIFT, OTHER
    }

    public Income() {}

    public Income(UUID id, UUID userId, BigDecimal amount, String currency,
                  IncomeSource sourceType, LocalDate incomeDate,
                  String description, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.amount = amount;
        this.currency = currency;
        this.sourceType = sourceType;
        this.incomeDate = incomeDate;
        this.description = description;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Método de negocio
    public boolean belongsTo(UUID userId) {
        return this.userId.equals(userId);
    }

    // Getters y Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public IncomeSource getSourceType() { return sourceType; }
    public void setSourceType(IncomeSource sourceType) { this.sourceType = sourceType; }

    public LocalDate getIncomeDate() { return incomeDate; }
    public void setIncomeDate(LocalDate incomeDate) { this.incomeDate = incomeDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
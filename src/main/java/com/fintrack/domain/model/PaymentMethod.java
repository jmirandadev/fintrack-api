package com.fintrack.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class PaymentMethod {

    private UUID id;
    private UUID userId;     // null = método global
    private String name;
    private PaymentType type;
    private boolean isActive;
    private LocalDateTime createdAt;

    public enum PaymentType {
        CASH, DEBIT_CARD, CREDIT_CARD, TRANSFER, YAPE, PLIN, OTHER
    }

    public PaymentMethod() {}

    public PaymentMethod(UUID id, UUID userId, String name,
                         PaymentType type, boolean isActive, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    // Método de negocio
    public boolean isGlobal() {
        return this.userId == null;
    }

    // Getters y Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public PaymentType getType() { return type; }
    public void setType(PaymentType type) { this.type = type; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
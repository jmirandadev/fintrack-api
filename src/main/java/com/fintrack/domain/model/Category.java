package com.fintrack.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Category {

    private UUID id;
    private UUID userId;     // null = categoría global
    private String name;
    private String icon;
    private String color;
    private boolean isActive;
    private LocalDateTime createdAt;

    public Category() {}

    public Category(UUID id, UUID userId, String name, String icon,
                    String color, boolean isActive, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.icon = icon;
        this.color = color;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    // Método de negocio — una categoría es global si no tiene usuario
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

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
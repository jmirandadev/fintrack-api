package com.fintrack.application.dto.response;

import java.util.UUID;

public class CategoryResponse {

    private UUID id;
    private String name;
    private String icon;
    private String color;
    private boolean isGlobal;

    public CategoryResponse() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public boolean isGlobal() { return isGlobal; }
    public void setGlobal(boolean global) { isGlobal = global; }
}
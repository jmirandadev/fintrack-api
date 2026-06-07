package com.fintrack.application.dto.response;

import java.util.UUID;

public class PaymentMethodResponse {

    private UUID id;
    private String name;
    private String type;
    private boolean isGlobal;

    public PaymentMethodResponse() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean isGlobal() { return isGlobal; }
    public void setGlobal(boolean global) { isGlobal = global; }
}
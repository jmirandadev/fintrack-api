package com.fintrack.application.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public class BudgetRequest {

    @NotNull(message = "El monto límite es obligatorio")
    @DecimalMin(value = "0.01", message = "El límite debe ser mayor a 0")
    private BigDecimal limitAmount;

    @NotBlank(message = "La moneda es obligatoria")
    @Size(min = 3, max = 3)
    private String currency = "PEN";

    @NotNull(message = "El mes es obligatorio")
    @Min(value = 1) @Max(value = 12)
    private Integer month;

    @NotNull(message = "El año es obligatorio")
    @Min(value = 2000)
    private Integer year;

    private UUID categoryId;

    public BigDecimal getLimitAmount() { return limitAmount; }
    public void setLimitAmount(BigDecimal limitAmount) { this.limitAmount = limitAmount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }
}
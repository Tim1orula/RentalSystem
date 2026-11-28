package com.example.rental.dto;

import com.example.rental.entity.MaintenanceStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MaintenanceStatusRequest(
    @NotNull
    MaintenanceStatus status,

    @DecimalMin("0.00")
    BigDecimal cost
) {}

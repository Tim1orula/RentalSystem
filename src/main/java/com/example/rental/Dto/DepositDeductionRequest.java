package com.example.rental.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record DepositDeductionRequest(
        @NotNull
        @DecimalMin("0.01")
        BigDecimal amount,

        Long relatedChargeId,

        @Size(max = 150)
        String reference,

        String notes
) {}
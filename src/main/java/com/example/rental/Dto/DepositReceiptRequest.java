package com.example.rental.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record DepositReceiptRequest(
        @NotNull
        @DecimalMin("0.01")
        BigDecimal amount,

        @Size(max = 150)
        String reference,

        String notes
) {}
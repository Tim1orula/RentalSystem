package com.example.rental.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentClaimRequest(
        @NotNull @DecimalMin(value = "0.01", message = "Amount must be more than zero") BigDecimal amount,
        @NotBlank(message = "Enter the M-Pesa transaction code") @Size(max = 150) String mpesaCode
) {}

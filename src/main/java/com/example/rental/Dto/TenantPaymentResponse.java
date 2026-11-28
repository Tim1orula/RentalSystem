package com.example.rental.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TenantPaymentResponse(
        LocalDateTime paymentDate,
        BigDecimal amount,
        String paymentMethod,
        String reference
) {}

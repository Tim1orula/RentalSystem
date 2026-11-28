package com.example.rental.dto;

import com.example.rental.entity.ClaimStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentClaimResponse(
        Long id,
        String tenantName,
        String unitNumber,
        BigDecimal amount,
        String reference,
        ClaimStatus status,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt
) {}

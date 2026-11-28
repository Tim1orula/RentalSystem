package com.example.rental.dto;

import com.example.rental.entity.DepositStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SecurityDepositResponse(
        Long id,
        Long leaseId,
        Long tenantId,
        String tenantName,
        BigDecimal amountRequired,
        BigDecimal amountReceived,
        BigDecimal balance,
        DepositStatus status,
        LocalDateTime receivedAt
) {}
package com.example.rental.dto;

import com.example.rental.entity.DepositTransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DepositTransactionResponse(
        Long id,
        Long depositId,
        DepositTransactionType transactionType,
        BigDecimal amount,
        LocalDateTime transactionDate,
        Long relatedChargeId,
        String reference,
        String notes
) {}
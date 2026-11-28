package com.example.rental.dto;

import com.example.rental.entity.ChargeStatus;
import com.example.rental.entity.ChargeType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RentChargeResponse(
    Long id,
    Long leaseId,
    LocalDate periodStart,
    LocalDate periodEnd,
    LocalDate dueDate,
    BigDecimal amount,
    ChargeStatus status,
    LocalDateTime createdAt,
    ChargeType chargeType,
    String description
) {}

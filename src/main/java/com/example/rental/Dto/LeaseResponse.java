package com.example.rental.dto;

import com.example.rental.entity.LeaseStatus;
import com.example.rental.entity.RentFrequency;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LeaseResponse(
    Long id,
    Long unitId,
    String unitNumber,
    Long tenantId,
    String tenantName,
    LocalDate startDate,
    LocalDate endDate,
    BigDecimal rentAmount,
    RentFrequency rentFrequency,
    String dueDayOrRule,
    BigDecimal depositRequired,
    LeaseStatus status,
    LocalDateTime createdAt,
    LocalDateTime terminatedAt
) {}
package com.example.rental.dto;

import com.example.rental.entity.MaintenanceStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MaintenanceResponse(
    Long id,
    Long unitId,
    String unitNumber,
    Long propertyId,
    String propertyName,
    Long tenantId,
    String tenantName,
    String title,
    String description,
    MaintenanceStatus status,
    LocalDateTime reportedAt,
    LocalDateTime resolvedAt,
    BigDecimal cost
) {}

package com.example.rental.dto;

import com.example.rental.entity.MaintenanceStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TenantMaintenanceResponse(
        Long id,
        String title,
        String description,
        MaintenanceStatus status,
        LocalDateTime reportedAt,
        BigDecimal cost
) {}

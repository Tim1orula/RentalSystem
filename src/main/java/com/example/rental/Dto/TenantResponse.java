package com.example.rental.dto;

import com.example.rental.entity.TenantStatus;
import java.time.LocalDateTime;

public record TenantResponse(
    Long id,
    String name,
    String phone,
    String email,
    TenantStatus status
) {}
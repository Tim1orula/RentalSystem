package com.example.rental.dto;

import java.time.LocalDateTime;

public record MaintenanceLinkResponse(
    String link,
    LocalDateTime expiresAt
) {}

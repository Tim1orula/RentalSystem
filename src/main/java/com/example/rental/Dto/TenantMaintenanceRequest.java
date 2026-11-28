package com.example.rental.dto;

import jakarta.validation.constraints.*;

public record TenantMaintenanceRequest(
        @NotBlank(message = "Give the request a short title") @Size(max = 200) String title,
        @Size(max = 2000) String description
) {}

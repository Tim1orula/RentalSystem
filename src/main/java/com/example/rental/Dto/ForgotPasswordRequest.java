package com.example.rental.dto;

import jakarta.validation.constraints.NotBlank;

// accountType is "TENANT" or "LANDLORD". identifier is a phone or email for tenants,
// and an email or username for landlords.
public record ForgotPasswordRequest(
        @NotBlank String accountType,
        @NotBlank String identifier
) {}

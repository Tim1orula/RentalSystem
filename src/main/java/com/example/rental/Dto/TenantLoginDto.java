package com.example.rental.dto;

import jakarta.validation.constraints.NotBlank;

// Sign in with a phone number or an email address.
public record TenantLoginDto(
        @NotBlank(message = "Phone or email is required") String identifier,
        @NotBlank(message = "Password is required") String password
) {}

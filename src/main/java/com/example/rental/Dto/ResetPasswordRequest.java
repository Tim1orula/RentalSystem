package com.example.rental.dto;

import jakarta.validation.constraints.*;

public record ResetPasswordRequest(
        @NotBlank String token,
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String password
) {}

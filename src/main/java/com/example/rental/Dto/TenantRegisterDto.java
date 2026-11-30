package com.example.rental.dto;

import com.example.rental.validation.ValidEmail;
import com.example.rental.validation.ValidPhone;
import jakarta.validation.constraints.*;

// Registration only succeeds when the details match a tenant the landlord has already added.
public record TenantRegisterDto(
        String firstName,
        String lastName,
        @NotBlank(message = "Phone number is required") @ValidPhone String phone,
        @ValidEmail String email,
        @NotBlank(message = "National ID is required") String nationalId,
        @NotBlank(message = "Password can not be blank") @Size(min = 8, message = "Password must be at least 8 characters") String password
) {}

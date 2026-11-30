package com.example.rental.dto;

import com.example.rental.validation.ValidEmail;
import com.example.rental.validation.ValidPhone;
import jakarta.validation.constraints.*;

public record RegisterDto(
        @NotBlank(message = "First name can not be blank") String firstName,
        @NotBlank(message = "Last name can not be blank") String lastName,
        @NotBlank(message = "Username can not be blank") String username,
        @NotBlank(message = "Email can not be blank") @ValidEmail String email,
        @NotBlank(message = "Password can not be blank") @Size(min = 8) String password,
        @NotBlank(message = "Phone number is required") @ValidPhone String phone
) {}

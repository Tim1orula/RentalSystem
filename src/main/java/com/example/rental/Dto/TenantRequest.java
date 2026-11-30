package com.example.rental.dto;

import com.example.rental.validation.ValidEmail;
import com.example.rental.validation.ValidPhone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TenantRequest(

    @NotBlank
    @Size(max = 100)
    String firstName,

    @NotBlank
    @Size(max = 100)
    String lastName,

    @NotBlank
    @Size(max = 20)
    @ValidPhone
    String phone,

    @Size(max = 150)
    @ValidEmail
    String email,

    @Size(max = 50)
    String nationalId

) {}

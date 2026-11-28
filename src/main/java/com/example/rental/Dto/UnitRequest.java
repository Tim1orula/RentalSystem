package com.example.rental.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record UnitRequest(
    @NotNull Long propertyId,

    @NotBlank
    @Size(max = 50)
    String unitNumber,

    @Size(max = 50)
    String unitType,

    @NotNull
    @DecimalMin("0.00")
    BigDecimal defaultRentAmount,

    String description
) {}
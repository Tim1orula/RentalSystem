package com.example.rental.dto;

import com.example.rental.entity.UnitStatus;
import java.math.BigDecimal;

public record UnitResponse(
    Long id,
    Long propertyId,
    String unitNumber,
    String unitType,
    BigDecimal defaultRentAmount,
    UnitStatus status,
    String description
) {}
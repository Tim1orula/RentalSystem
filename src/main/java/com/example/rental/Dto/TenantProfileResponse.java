package com.example.rental.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// paybill and accountNumber are reserved for the paybill feature and are null for now.
public record TenantProfileResponse(
        String name,
        String property,
        String unit,
        LocalDate leaseEnds,
        BigDecimal outstanding,
        String paybill,
        String accountNumber,
        Long propertyId,
        boolean propertyHasImage
) {}

package com.example.rental.dto;

import com.example.rental.entity.RentFrequency;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

// Provide exactly one of tenantId (an existing tenant with an active lease
// with this landlord) or newTenant (details for a new tenant).
public record LeaseRequest(

    @NotNull
    Long unitId,

    Long tenantId,

    @Valid
    TenantRequest newTenant,

    @NotNull
    LocalDate startDate,

    LocalDate endDate,

    @NotNull
    @DecimalMin(value = "0.01")
    BigDecimal rentAmount,

    @NotNull
    RentFrequency rentFrequency,

    @Size(max = 100)
    String dueDayOrRule,

    @NotNull
    @DecimalMin(value = "0.00")
    BigDecimal depositRequired

) {}

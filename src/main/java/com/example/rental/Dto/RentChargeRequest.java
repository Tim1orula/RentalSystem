package com.example.rental.dto;

import com.example.rental.entity.ChargeType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

// chargeType defaults to RENT when omitted.
// description is required for UTILITY and OTHER charges.
public record RentChargeRequest(

    @NotNull
    Long leaseId,

    @NotNull
    LocalDate periodStart,

    @NotNull
    LocalDate periodEnd,

    @NotNull
    LocalDate dueDate,

    @NotNull
    @DecimalMin(value = "0.01")
    BigDecimal amount,

    ChargeType chargeType,

    @Size(max = 150)
    String description

) {}

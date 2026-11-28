package com.example.rental.dto;

import com.example.rental.entity.PaymentMethod;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentRequest(
@NotNull Long tenantId,
@NotNull Long leaseId,
@NotNull @DecimalMin(value = "0.01") BigDecimal amount,
@NotNull PaymentMethod paymentMethod,
@Size(max = 150) @NotBlank(message="Enter the payment reference") String reference,
String notes
) {}
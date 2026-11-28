package com.example.rental.dto;

import com.example.rental.entity.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
    Long id,
    Long tenantId,
    String tenantName,
    BigDecimal amount,
    LocalDateTime paymentDate,
    PaymentMethod paymentMethod,
    String reference,
    String notes
) {}
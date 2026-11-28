package com.example.rental.controller;

import com.example.rental.dto.PaymentRequest;
import com.example.rental.dto.PaymentResponse;
import com.example.rental.service.PaymentService;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@PreAuthorize("hasAuthority('LANDLORD')")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public PaymentResponse recordPayment(
            @Valid @RequestBody PaymentRequest request) {
        return paymentService.recordPayment(request);
    }

    @GetMapping("/tenant/{tenantId}")
    public List<PaymentResponse> getTenantPayments(
            @PathVariable Long tenantId) {
        return paymentService.getTenantPayments(tenantId);
    }

    @GetMapping("/{paymentId}")
    public PaymentResponse getPayment(
            @PathVariable Long paymentId) {
        return paymentService.getPayment(paymentId);
    }

    @GetMapping("/property/{propertyId}")
    public List<PaymentResponse> getPropertyPayments(
            @PathVariable Long propertyId) {
        return paymentService.getPropertyPayments(propertyId);
    }

}

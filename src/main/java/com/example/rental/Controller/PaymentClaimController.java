package com.example.rental.controller;

import com.example.rental.dto.PaymentClaimResponse;
import com.example.rental.service.PaymentClaimService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Landlord side of tenant payment reports: review, confirm or reject.
@RestController
@RequestMapping("/api/payment-claims")
@PreAuthorize("hasAuthority('LANDLORD')")
public class PaymentClaimController {

    private final PaymentClaimService claims;

    public PaymentClaimController(PaymentClaimService claims) {
        this.claims = claims;
    }

    @GetMapping("/pending")
    public List<PaymentClaimResponse> pending() {
        return claims.pendingForLandlord();
    }

    @PostMapping("/{id}/confirm")
    public PaymentClaimResponse confirm(@PathVariable Long id) {
        return claims.confirm(id);
    }

    @PostMapping("/{id}/reject")
    public PaymentClaimResponse reject(@PathVariable Long id) {
        return claims.reject(id);
    }
}

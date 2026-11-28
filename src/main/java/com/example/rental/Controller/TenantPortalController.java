package com.example.rental.controller;

import com.example.rental.dto.*;
import com.example.rental.service.PaymentClaimService;
import com.example.rental.service.TenantMaintenanceService;
import com.example.rental.tenant.TenantPortalService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Tenant home screen. Every endpoint works on the signed-in tenant only.
@RestController
@RequestMapping("/api/tenant")
@PreAuthorize("hasAuthority('TENANT')")
public class TenantPortalController {

    private final TenantPortalService portal;
    private final PaymentClaimService claims;
    private final TenantMaintenanceService maintenance;

    public TenantPortalController(
            TenantPortalService portal,
            PaymentClaimService claims,
            TenantMaintenanceService maintenance) {
        this.portal = portal;
        this.claims = claims;
        this.maintenance = maintenance;
    }

    @GetMapping("/me")
    public TenantProfileResponse me(Authentication authentication) {
        return portal.profile(tenantId(authentication));
    }

    @GetMapping("/payments")
    public List<TenantPaymentResponse> payments(Authentication authentication) {
        return portal.payments(tenantId(authentication));
    }

    @GetMapping("/payment-claims")
    public List<PaymentClaimResponse> paymentClaims(Authentication authentication) {
        return claims.forTenant(tenantId(authentication));
    }

    @PostMapping("/payment-claims")
    public ResponseEntity<PaymentClaimResponse> reportPayment(
            Authentication authentication,
            @Valid @RequestBody PaymentClaimRequest request) {
        return ResponseEntity.status(201).body(claims.submit(tenantId(authentication), request));
    }

    @GetMapping("/maintenance")
    public List<TenantMaintenanceResponse> maintenance(Authentication authentication) {
        return maintenance.forTenant(tenantId(authentication));
    }

    @PostMapping("/maintenance")
    public ResponseEntity<TenantMaintenanceResponse> reportProblem(
            Authentication authentication,
            @Valid @RequestBody TenantMaintenanceRequest request) {
        return ResponseEntity.status(201).body(maintenance.submit(tenantId(authentication), request));
    }

    // The token subject is "tenant:<id>", set by JwtService.generateTenantToken.
    private static Long tenantId(Authentication authentication) {
        return Long.valueOf(authentication.getName().substring("tenant:".length()));
    }
}

package com.example.rental.service;

import com.example.rental.dto.*;
import com.example.rental.entity.*;
import com.example.rental.exception.ConflictException;
import com.example.rental.exception.ResourceNotFoundException;
import com.example.rental.repository.*;
import com.example.rental.notification.NotificationTemplates;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentClaimService {

    private final PaymentClaimRepository claims;
    private final PaymentRepository payments;
    private final TenantRepository tenants;
    private final LandlordRepository landlords;
    private final PaymentService paymentService;
    private final com.example.rental.notification.NotificationService notifications;

    public PaymentClaimService(
            PaymentClaimRepository claims,
            PaymentRepository payments,
            TenantRepository tenants,
            LandlordRepository landlords,
            PaymentService paymentService,
            com.example.rental.notification.NotificationService notifications) {
        this.claims = claims;
        this.payments = payments;
        this.tenants = tenants;
        this.landlords = landlords;
        this.paymentService = paymentService;
        this.notifications = notifications;
    }

    // ---------- Tenant side ----------

    @Transactional
    public PaymentClaimResponse submit(Long tenantId, PaymentClaimRequest request) {
        Tenant tenant = tenants.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        Lease lease = tenant.getLeases().stream()
                .filter(l -> l.getStatus() == LeaseStatus.ACTIVE)
                .findFirst()
                .orElseThrow(() -> new ConflictException("You have no active lease to report a payment for"));

        String code = request.mpesaCode().trim().toUpperCase();
        if (claims.existsByReference(code) || payments.existsByReference(code)) {
            throw new ConflictException("This M-Pesa code has already been reported.");
        }

        PaymentClaim claim = new PaymentClaim();
        claim.setTenant(tenant);
        claim.setLease(lease);
        claim.setAmount(request.amount());
        claim.setReference(code);
        claim.setStatus(ClaimStatus.PENDING);
        PaymentClaim saved = claims.save(claim);
        notifications.notifyLandlord(
                lease.getUnit().getProperty().getLandlord(),
                NotificationType.TENANT_REPORT,
                NotificationTemplates.reportedPaymentSubject(),
                NotificationTemplates.reportedPaymentBody(
                        tenant.getFirstName() + " " + tenant.getLastName(),
                        lease.getUnit().getUnitNumber(),
                        request.amount().toPlainString(),
                        code));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<PaymentClaimResponse> forTenant(Long tenantId) {
        return claims.findByTenantIdOrderByCreatedAtDesc(tenantId).stream().map(this::toResponse).toList();
    }

    // ---------- Landlord side ----------

    @Transactional(readOnly = true)
    public List<PaymentClaimResponse> pendingForLandlord() {
        return claims.findByLeaseUnitPropertyLandlordIdAndStatusOrderByCreatedAtAsc(
                currentLandlordId(), ClaimStatus.PENDING).stream().map(this::toResponse).toList();
    }

    // Confirming records a normal payment, so it appears in the payments list and the reports.
    @Transactional
    public PaymentClaimResponse confirm(Long claimId) {
        PaymentClaim claim = findPendingForLandlord(claimId);

        paymentService.recordPayment(new PaymentRequest(
                claim.getTenant().getId(),
                claim.getLease().getId(),
                claim.getAmount(),
                PaymentMethod.MPESA,
                claim.getReference(),
                "Confirmed from a tenant report"));

        claim.setStatus(ClaimStatus.CONFIRMED);
        claim.setResolvedAt(LocalDateTime.now());
        return toResponse(claims.save(claim));
    }

    @Transactional
    public PaymentClaimResponse reject(Long claimId) {
        PaymentClaim claim = findPendingForLandlord(claimId);
        claim.setStatus(ClaimStatus.REJECTED);
        claim.setResolvedAt(LocalDateTime.now());
        return toResponse(claims.save(claim));
    }

    private PaymentClaim findPendingForLandlord(Long claimId) {
        PaymentClaim claim = claims.findByIdAndLeaseUnitPropertyLandlordId(claimId, currentLandlordId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment claim not found"));
        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new ConflictException("This claim has already been " + claim.getStatus().name().toLowerCase());
        }
        return claim;
    }

    private Long currentLandlordId() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return landlords.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Landlord not found."))
                .getId();
    }

    private PaymentClaimResponse toResponse(PaymentClaim c) {
        return new PaymentClaimResponse(
                c.getId(),
                c.getTenant().getFirstName() + " " + c.getTenant().getLastName(),
                c.getLease().getUnit().getUnitNumber(),
                c.getAmount(),
                c.getReference(),
                c.getStatus(),
                c.getCreatedAt(),
                c.getResolvedAt());
    }
}

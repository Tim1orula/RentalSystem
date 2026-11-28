package com.example.rental.service;

import com.example.rental.dto.MaintenanceLinkResponse;
import com.example.rental.entity.*;
import com.example.rental.exception.ConflictException;
import com.example.rental.exception.ResourceNotFoundException;
import com.example.rental.repository.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class MaintenanceAccessTokenService {

    private final MaintenanceAccessTokenRepository tokenRepository;
    private final LeaseRepository leaseRepository;
    private final LandlordRepository landlordRepository;
    private final MaintenanceNotificationService maintenanceNotificationService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${rentflow.maintenance-link.validity-months:3}")
    private int validityMonths;

    @Value("${rentflow.frontend.base-url}")
    private String frontendBaseUrl;

    public MaintenanceAccessTokenService(
            MaintenanceAccessTokenRepository tokenRepository,
            LeaseRepository leaseRepository,
            LandlordRepository landlordRepository,
            MaintenanceNotificationService maintenanceNotificationService) {
        this.tokenRepository = tokenRepository;
        this.leaseRepository = leaseRepository;
        this.landlordRepository = landlordRepository;
        this.maintenanceNotificationService = maintenanceNotificationService;
    }

    /**
     * Revokes any earlier links for the lease and issues a new one. The raw
     * token only exists in the returned value, and only its hash is stored.
     * The caller is responsible for authorization and for holding the lease lock.
     */
    @Transactional
    public MaintenanceLinkResponse issueLink(Lease lease) {
        tokenRepository.findByLeaseIdAndRevokedFalse(lease.getId())
                .forEach(t -> t.setRevoked(true));

        LocalDateTime expiresAt = LocalDateTime.now().plusMonths(validityMonths);
        String rawToken = createToken(lease, expiresAt);

        return new MaintenanceLinkResponse(
                frontendBaseUrl + "/maintenance?token=" + rawToken,
                expiresAt);
    }

    /**
     * Landlord action: issues a fresh link for an active lease and sends it
     * to the tenant as a notification. The link is also returned so the
     * landlord can see it was issued.
     */
    @Transactional
    public MaintenanceLinkResponse issueNewLink(Long leaseId) {
        Long landlordId = currentLandlordId();

        // Locking the lease stops two concurrent re-issues from both
        // revoking, then both creating, leaving two live links.
        Lease lease = leaseRepository
                .findByIdForUpdateAndLandlord(leaseId, landlordId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Lease not found"));

        if (lease.getStatus() != LeaseStatus.ACTIVE) {
            throw new ConflictException(
                    "Maintenance links can only be issued for active leases");
        }

        MaintenanceLinkResponse link = issueLink(lease);
        return link;
    }

    @Transactional(readOnly = true)
    public Lease validateToken(String rawToken) {
        String tokenHash = hashToken(rawToken);

        MaintenanceAccessToken token = tokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid maintenance link"));

        if (token.isRevoked()
                || !token.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Maintenance link has expired or been revoked");
        }

        return token.getLease();
    }

    private String createToken(Lease lease, LocalDateTime expiresAt) {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        MaintenanceAccessToken token = new MaintenanceAccessToken();
        token.setLease(lease);
        token.setTokenHash(hashToken(rawToken));
        token.setExpiresAt(expiresAt);
        tokenRepository.save(token);

        return rawToken;
    }

    private Long currentLandlordId() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return landlordRepository.findByUserUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Landlord not found."))
                .getId();
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to hash maintenance token", e);
        }
    }
}

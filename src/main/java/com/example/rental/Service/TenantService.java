
package com.example.rental.service;

import com.example.rental.dto.*;
import com.example.rental.entity.*;
import com.example.rental.repository.*;
import com.example.rental.exception.*;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class TenantService {

    private final TenantRepository tenantRepository;
    private final LandlordRepository landlordRepository;

    public TenantService(
            TenantRepository tenantRepository,
            LandlordRepository landlordRepository) {
        this.tenantRepository = tenantRepository;
        this.landlordRepository = landlordRepository;
    }

    private Landlord currentLandlord() {
        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return landlordRepository.findByUserUsername(username)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Landlord profile not found"
                    ));
    }

    private TenantResponse toResponse(Tenant tenant) {
        return new TenantResponse(
            tenant.getId(),
            tenant.getFirstName() + " " + tenant.getLastName(),
            tenant.getPhone(),
            tenant.getEmail(),
            tenant.getStatus()
        );
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                "Tenant email is required"
            );
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }

    /*
     * A tenant is visible to a landlord only if that tenant
     * has a lease on one of the landlord's properties.
     */
    private Tenant ownedTenant(Long tenantId) {
        Long landlordId = currentLandlord().getId();

        return tenantRepository.findTenantsForLandlord(landlordId)
                .stream()
                .filter(t -> t.getId().equals(tenantId))
                .findFirst()
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Tenant not found"
                    ));
    }

    /*
     * Register a new tenant identity. An existing email is rejected,
     * so another landlord's tenant details are never returned.
     */
    public TenantResponse create(TenantRequest request) {
        currentLandlord();

        String email = normalizeEmail(request.email());

        Tenant existing = tenantRepository
                .findByEmailIgnoreCase(email)
                .orElse(null);

        if (existing != null) {
            throw new ConflictException(
                "A tenant with this email already exists. "
                + "Create a lease for this tenant instead."
            );
        }

        Tenant tenant = new Tenant();
        tenant.setFirstName(request.firstName().trim());
        tenant.setLastName(request.lastName().trim());
        tenant.setPhone(request.phone().trim());
        tenant.setEmail(email);
        tenant.setNationalId(blankToNull(request.nationalId()));

        return toResponse(tenantRepository.save(tenant));
    }

    @Transactional(readOnly = true)
    public List<TenantResponse> getAll() {
        Long landlordId = currentLandlord().getId();

        return tenantRepository
                .findTenantsForLandlord(landlordId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TenantResponse getById(Long tenantId) {
        return toResponse(ownedTenant(tenantId));
    }

    /*
     * Identity/contact updates affect the shared tenant record.
     * Restrict updates to tenants already associated with this
     * landlord, and reject email changes that collide with
     * another tenant's identity.
     */
    public TenantResponse update(
            Long tenantId,
            TenantRequest request) {

        Tenant tenant = ownedTenant(tenantId);
        String email = normalizeEmail(request.email());

        tenantRepository.findByEmailIgnoreCase(email)
                .filter(existing ->
                    !existing.getId().equals(tenant.getId()))
                .ifPresent(existing -> {
                    throw new ConflictException(
                        "Another tenant already uses this email"
                    );
                });

        tenant.setFirstName(request.firstName().trim());
        tenant.setLastName(request.lastName().trim());
        tenant.setPhone(request.phone().trim());
        tenant.setEmail(email);
        tenant.setNationalId(blankToNull(request.nationalId()));

        return toResponse(tenantRepository.save(tenant));
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}

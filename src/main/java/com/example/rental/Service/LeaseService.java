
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
import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@Transactional
public class LeaseService {

    private final LeaseRepository leaseRepository;
    private final UnitRepository unitRepository;
    private final TenantRepository tenantRepository;
    private final LandlordRepository landlordRepository;
    private final SecurityDepositRepository securityDepositRepository;
    private final RentChargeRepository rentChargeRepository;
    public LeaseService(
            LeaseRepository leaseRepository,
            UnitRepository unitRepository,
            TenantRepository tenantRepository,
            LandlordRepository landlordRepository,
            SecurityDepositRepository securityDepositRepository,
            RentChargeRepository rentChargeRepository) {

        this.leaseRepository = leaseRepository;
        this.unitRepository = unitRepository;
        this.tenantRepository = tenantRepository;
        this.landlordRepository = landlordRepository;
        this.securityDepositRepository = securityDepositRepository;
        this.rentChargeRepository = rentChargeRepository;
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

    private LeaseResponse toResponse(Lease lease) {
        return new LeaseResponse(
            lease.getId(),
            lease.getUnit().getId(),
            lease.getUnit().getUnitNumber(),
            lease.getTenant().getId(),
            lease.getTenant().getFirstName() + " "
                + lease.getTenant().getLastName(),
            lease.getStartDate(),
            lease.getEndDate(),
            lease.getRentAmount(),
            lease.getRentFrequency(),
            lease.getDueDayOrRule(),
            lease.getDepositRequired(),
            lease.getStatus(),
            lease.getCreatedAt(),
            lease.getTerminatedAt()
        );
    }
    @Transactional
    public LeaseResponse create(LeaseRequest request) {
        Landlord landlord = currentLandlord();

        if (request.endDate() != null
                && request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                "Lease end date cannot be before its start date"
            );
        }

        // Lock the unit so two concurrent requests cannot both create a
        // pending lease for it. The availability checks below run under the lock.
        Unit unit = unitRepository.findByIdForUpdate(request.unitId())
                .orElseThrow(() ->
                    new ResourceNotFoundException("Unit not found"));

        // A landlord can lease only their own unit.
        if (!unit.getProperty().getLandlord().getId()
                .equals(landlord.getId())) {
            throw new AccessDeniedException(
                "You do not own this unit's property"
            );
        }

        if (unit.getStatus() != UnitStatus.AVAILABLE) {
            throw new ConflictException(
                "Unit is not available for leasing"
            );
        }

        if (leaseRepository.existsByUnitIdAndStatus(
                unit.getId(), LeaseStatus.PENDING_PAYMENT)) {
            throw new ConflictException(
                "This unit already has a pending lease"
            );
        }

        Tenant tenant = resolveTenant(request, landlord);

        Lease lease = new Lease();
        lease.setUnit(unit);
        lease.setTenant(tenant);
        lease.setStartDate(request.startDate());
        lease.setEndDate(request.endDate());
        lease.setRentAmount(request.rentAmount());
        lease.setRentFrequency(request.rentFrequency());
        lease.setDueDayOrRule(request.dueDayOrRule());
        lease.setDepositRequired(request.depositRequired());
        lease.setStatus(LeaseStatus.PENDING_PAYMENT);
        Lease savedLease = leaseRepository.save(lease);

        // Create the first rent charge while the lease is pending payment.
        LocalDate periodStart = request.startDate();
        LocalDate periodEnd = switch (request.rentFrequency()) {
            case MONTHLY -> periodStart.plusMonths(1).minusDays(1);
            case QUARTERLY -> periodStart.plusMonths(3).minusDays(1);
            case YEARLY -> periodStart.plusYears(1).minusDays(1);
        };

        RentCharge initialCharge = new RentCharge();
        initialCharge.setLease(savedLease);
        initialCharge.setPeriodStart(periodStart);
        initialCharge.setPeriodEnd(periodEnd);
        initialCharge.setDueDate(periodStart);
        initialCharge.setAmount(request.rentAmount());
        initialCharge.setStatus(ChargeStatus.UNPAID);
        rentChargeRepository.save(initialCharge);
        // The unit should remain AVAILABLE until required payments
        // are confirmed by the payment/allocation workflow.
        SecurityDeposit deposit = new SecurityDeposit();
        deposit.setLease(savedLease);
        deposit.setAmountRequired(
            request.depositRequired() != null 
                ? request.depositRequired() 
                : BigDecimal.ZERO
        );
        deposit.setAmountReceived(BigDecimal.ZERO);
        deposit.setStatus(DepositStatus.PENDING);
        
        securityDepositRepository.save(deposit);
        return toResponse(savedLease);
    }

    @Transactional(readOnly = true)
    public LeaseResponse getById(Long leaseId) {
        return toResponse(ownedLease(leaseId));
    }

    @Transactional(readOnly = true)
    public List<LeaseResponse> getAll() {
        Long landlordId = currentLandlord().getId();

        return leaseRepository
                .findByUnitPropertyLandlordId(landlordId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Lease ownedLease(Long leaseId) {
        Landlord landlord = currentLandlord();

        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Lease not found"));

        if (!lease.getUnit().getProperty().getLandlord().getId()
                .equals(landlord.getId())) {
            throw new AccessDeniedException(
                "You do not own this lease"
            );
        }

        return lease;
    }

    /*
     * Uses an existing tenant the landlord already works with, or creates
     * a tenant from the details given. Tenants are identified by email.
     */
    private Tenant resolveTenant(LeaseRequest request, Landlord landlord) {
        boolean chooseExisting = request.tenantId() != null;
        boolean addNew = request.newTenant() != null;

        if (chooseExisting == addNew) {
            throw new ConflictException(
                "Choose an existing tenant or enter a new tenant, not both"
            );
        }

        if (chooseExisting) {
            // Only tenants with an active lease with this landlord can be chosen.
            return tenantRepository
                    .findTenantsForLandlord(landlord.getId())
                    .stream()
                    .filter(t -> t.getId().equals(request.tenantId()))
                    .findFirst()
                    .orElseThrow(() ->
                        new ResourceNotFoundException("Tenant not found"));
        }

        TenantRequest details = request.newTenant();
        String email = details.email() == null
                ? "" : details.email().trim().toLowerCase(Locale.ROOT);

        if (email.isEmpty()) {
            throw new ConflictException("Tenant email is required");
        }

        return tenantRepository.findByEmailIgnoreCase(email)
                .orElseGet(() -> {
                    Tenant tenant = new Tenant();
                    tenant.setFirstName(details.firstName().trim());
                    tenant.setLastName(details.lastName().trim());
                    tenant.setPhone(details.phone().trim());
                    tenant.setEmail(email);
                    tenant.setNationalId(
                            details.nationalId() == null
                                    || details.nationalId().isBlank()
                                    ? null : details.nationalId().trim());
                    return tenantRepository.save(tenant);
                });
    }
}

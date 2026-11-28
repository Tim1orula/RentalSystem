package com.example.rental.service;

import com.example.rental.dto.*;
import com.example.rental.entity.*;
import com.example.rental.repository.*;
import com.example.rental.exception.*;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class RentChargeService {

    private final RentChargeRepository rentChargeRepository;
    private final LeaseRepository leaseRepository;
    private final LandlordRepository landlordRepository;
    private final TenantRepository tenantRepository;
    private final TenantCreditRepository tenantCreditRepository;
    private final CreditAllocationRepository creditAllocationRepository;
    private final PaymentAllocationRepository paymentAllocationRepository;

    private final com.example.rental.notification.NotificationService notificationService;

    public RentChargeService(
            com.example.rental.notification.NotificationService notificationService,
            RentChargeRepository rentChargeRepository,
            LeaseRepository leaseRepository,
            LandlordRepository landlordRepository,
            TenantRepository tenantRepository,
            TenantCreditRepository tenantCreditRepository,
            CreditAllocationRepository creditAllocationRepository,
            PaymentAllocationRepository paymentAllocationRepository) {

        this.notificationService = notificationService;
        this.rentChargeRepository = rentChargeRepository;
        this.leaseRepository = leaseRepository;
        this.landlordRepository = landlordRepository;
        this.tenantRepository = tenantRepository;
        this.tenantCreditRepository = tenantCreditRepository;
        this.creditAllocationRepository = creditAllocationRepository;
        this.paymentAllocationRepository = paymentAllocationRepository;
    }

    private Landlord currentLandlord() {
        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        return landlordRepository.findByUserUsername(username)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Landlord profile not found"));
    }

    private Lease ownedLease(Long leaseId) {
        Landlord landlord = currentLandlord();

        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Lease not found"));

        if (!lease.getUnit().getProperty().getLandlord()
                .getId().equals(landlord.getId())) {
            throw new AccessDeniedException(
                "You do not own this lease");
        }

        return lease;
    }

    private RentChargeResponse toResponse(RentCharge charge) {
        return new RentChargeResponse(
            charge.getId(),
            charge.getLease().getId(),
            charge.getPeriodStart(),
            charge.getPeriodEnd(),
            charge.getDueDate(),
            charge.getAmount(),
            charge.getStatus(),
            charge.getCreatedAt(),
            charge.getChargeType(),
            charge.getDescription()
        );
    }
    @Transactional
    public RentChargeResponse create(RentChargeRequest request) {

        Landlord landlord = currentLandlord();
        Lease lease = ownedLease(request.leaseId());

        if (request.periodEnd().isBefore(request.periodStart())) {
            throw new IllegalArgumentException(
                "Period end cannot be before period start");
        }

        if (request.dueDate().isBefore(request.periodStart())) {
            throw new ConflictException(
                "Due date cannot be before the charge period starts");
        }

        if (request.amount() == null
                || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ConflictException(
                "Rent charge amount must be greater than zero");
        }

        ChargeType type = request.chargeType() == null
                ? ChargeType.RENT : request.chargeType();
        String description = request.description() == null
                ? null : request.description().trim();

        if (type == ChargeType.RENT) {
            // Pending leases may receive only their initial rent charge.
            if (lease.getStatus() != LeaseStatus.ACTIVE) {
                boolean initialChargeAlreadyExists =
                        !rentChargesOf(lease.getId()).isEmpty();
                if (lease.getStatus() != LeaseStatus.PENDING_PAYMENT
                        || initialChargeAlreadyExists) {
                    throw new ConflictException(
                        "Rent charges can only be created for active leases, except the initial charge");
                }
            }
        } else {
            if (lease.getStatus() != LeaseStatus.ACTIVE) {
                throw new ConflictException(
                    "Utility and other charges can only be added to active leases");
            }
            if (description == null || description.isEmpty()) {
                throw new ConflictException(
                    "A description is required for utility and other charges");
            }
        }

        Tenant tenant = tenantRepository
        .findByIdForUpdate(lease.getTenant().getId())
        .orElseThrow(() ->
            new ResourceNotFoundException("Tenant not found"));

        boolean duplicate = type == ChargeType.RENT
                && rentChargesOf(lease.getId()).stream().anyMatch(c ->
                        c.getPeriodStart().equals(request.periodStart())
                        && c.getPeriodEnd().equals(request.periodEnd()));

        if (duplicate) {
            throw new ConflictException(
                "A rent charge already exists for this period");
        }

        RentCharge charge = new RentCharge();
        charge.setLease(lease);
        charge.setPeriodStart(request.periodStart());
        charge.setPeriodEnd(request.periodEnd());
        charge.setDueDate(request.dueDate());
        charge.setAmount(request.amount());
        charge.setStatus(ChargeStatus.UNPAID);
        charge.setChargeType(type);
        charge.setDescription(description);

        charge = rentChargeRepository.save(charge);
        notifyTenantOfCharge(charge);

        applyAvailableCredits(charge, tenant);

        return toResponse(charge);
    }

    private void applyAvailableCredits(
            RentCharge charge,
            Tenant tenant) {

        BigDecimal paid = paymentAllocationRepository
                .sumAllocatedToCharge(charge.getId());

        BigDecimal credited = creditAllocationRepository
                .sumCreditAppliedToCharge(charge.getId());

        BigDecimal outstanding = charge.getAmount()
                .subtract(paid)
                .subtract(credited);

        List<TenantCredit> credits =
                tenantCreditRepository.findAvailableCreditsForUpdate(
                    tenant.getId(),
                    List.of(
                        CreditStatus.AVAILABLE,
                        CreditStatus.PARTIALLY_USED
                    ));

        for (TenantCredit credit : credits) {

            if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal remainingCredit = credit.getRemainingAmount();

            if (remainingCredit.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal applied = remainingCredit.min(outstanding);

            CreditAllocation allocation = new CreditAllocation();
            allocation.setCredit(credit);
            allocation.setCharge(charge);
            allocation.setAmountApplied(applied);

            creditAllocationRepository.save(allocation);

            remainingCredit = remainingCredit.subtract(applied);
            credit.setRemainingAmount(remainingCredit);

            credit.setStatus(
                remainingCredit.compareTo(BigDecimal.ZERO) == 0
                    ? CreditStatus.USED
                    : CreditStatus.PARTIALLY_USED
            );

            tenantCreditRepository.save(credit);

            outstanding = outstanding.subtract(applied);
        }

        if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
            charge.setStatus(ChargeStatus.PAID);
        } else if (outstanding.compareTo(charge.getAmount()) < 0) {
            charge.setStatus(ChargeStatus.PARTIALLY_PAID);
        } else {
            charge.setStatus(ChargeStatus.UNPAID);
        }
    }

    @Transactional(readOnly = true)
    public List<RentChargeResponse> getByLease(Long leaseId) {

        ownedLease(leaseId);

        return rentChargeRepository
                .findByLeaseIdOrderByDueDateAsc(leaseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RentChargeResponse getById(Long chargeId) {

        RentCharge charge = rentChargeRepository.findById(chargeId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Rent charge not found"));

        ownedLease(charge.getLease().getId());

        return toResponse(charge);
    }

    /**
     * Creates a charge for a period without a logged-in landlord, used by
     * the automatic generator. Returns null if the period is already covered
     * by an existing charge, so repeated runs never create duplicates.
     */
    @Transactional
    public RentCharge createGeneratedCharge(
            Long leaseId,
            java.time.LocalDate periodStart,
            java.time.LocalDate periodEnd,
            BigDecimal amount) {

        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Lease not found"));

        Tenant tenant = tenantRepository
                .findByIdForUpdate(lease.getTenant().getId())
                .orElseThrow(() ->
                    new ResourceNotFoundException("Tenant not found"));

        boolean covered = rentChargesOf(leaseId).stream().anyMatch(c ->
                !c.getPeriodEnd().isBefore(periodStart)
                && !c.getPeriodStart().isAfter(periodEnd));

        if (covered) {
            return null;
        }

        RentCharge charge = new RentCharge();
        charge.setLease(lease);
        charge.setPeriodStart(periodStart);
        charge.setPeriodEnd(periodEnd);
        charge.setDueDate(periodStart);
        charge.setAmount(amount);
        charge.setStatus(ChargeStatus.UNPAID);

        charge = rentChargeRepository.save(charge);
        notifyTenantOfCharge(charge);
        applyAvailableCredits(charge, tenant);

        return charge;
    }


    // Tells the tenant about a new charge through their usual channels (SMS and/or email).
    private void notifyTenantOfCharge(RentCharge charge) {
        Lease lease = charge.getLease();
        notificationService.notifyTenant(
                lease.getTenant(),
                lease,
                com.example.rental.entity.NotificationType.RENT_CHARGE_ADDED,
                com.example.rental.notification.NotificationTemplates.rentChargeSubject(),
                com.example.rental.notification.NotificationTemplates.rentChargeBody(
                        lease.getTenant().getFirstName(),
                        charge.getAmount().toPlainString(),
                        lease.getUnit().getUnitNumber(),
                        charge.getDueDate(),
                        charge.getDescription()));
    }

    private List<RentCharge> rentChargesOf(Long leaseId) {
        return rentChargeRepository.findByLeaseIdOrderByDueDateAsc(leaseId)
                .stream()
                .filter(c -> c.getChargeType() == ChargeType.RENT)
                .toList();
    }

}

package com.example.rental.service;

import com.example.rental.dto.*;
import com.example.rental.entity.*;
import com.example.rental.exception.*;
import com.example.rental.repository.*;
import com.example.rental.dto.MaintenanceLinkResponse;
import com.example.rental.notification.NotificationService;
import com.example.rental.notification.NotificationTemplates;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final TenantRepository tenantRepository;
    private final LandlordRepository landlordRepository;
    private final LeaseRepository leaseRepository;
    private final RentChargeRepository rentChargeRepository;
    private final PaymentAllocationRepository allocationRepository;
    private final CreditAllocationRepository creditAllocationRepository;
    private final TenantCreditRepository tenantCreditRepository;
    private final SecurityDepositRepository securityDepositRepository;
    private final DepositTransactionRepository depositTransactionRepository;
    private final MaintenanceAccessTokenService maintenanceAccessTokenService;
    private final MaintenanceNotificationService maintenanceNotificationService;
    private final NotificationService notificationService;

    public PaymentService(
            PaymentRepository paymentRepository,
            TenantRepository tenantRepository,
            LandlordRepository landlordRepository,
            LeaseRepository leaseRepository,
            RentChargeRepository rentChargeRepository,
            PaymentAllocationRepository allocationRepository,
            CreditAllocationRepository creditAllocationRepository,
            TenantCreditRepository tenantCreditRepository,
            SecurityDepositRepository securityDepositRepository,
            DepositTransactionRepository depositTransactionRepository,
            MaintenanceAccessTokenService maintenanceAccessTokenService,
            MaintenanceNotificationService maintenanceNotificationService,
            NotificationService notificationService) {

        this.paymentRepository = paymentRepository;
        this.tenantRepository = tenantRepository;
        this.landlordRepository = landlordRepository;
        this.leaseRepository = leaseRepository;
        this.rentChargeRepository = rentChargeRepository;
        this.allocationRepository = allocationRepository;
        this.creditAllocationRepository = creditAllocationRepository;
        this.tenantCreditRepository = tenantCreditRepository;
        this.securityDepositRepository = securityDepositRepository;
        this.depositTransactionRepository = depositTransactionRepository;
        this.maintenanceAccessTokenService = maintenanceAccessTokenService;
        this.maintenanceNotificationService = maintenanceNotificationService;
        this.notificationService = notificationService;
    }

    private Landlord currentLandlord() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return landlordRepository.findByUserUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Landlord profile not found"));
    }

    private PaymentResponse toResponse(Payment payment) {
        Tenant tenant = payment.getTenant();

        return new PaymentResponse(
                payment.getId(),
                tenant.getId(),
                tenant.getFirstName() + " " + tenant.getLastName(),
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getPaymentMethod(),
                payment.getReference(),
                payment.getNotes()
        );
    }

    private boolean ownsLease(Lease lease, Long landlordId) {
        return lease.getUnit() != null
                && lease.getUnit().getProperty() != null
                && lease.getUnit().getProperty().getLandlord() != null
                && landlordId.equals(
                        lease.getUnit().getProperty()
                                .getLandlord().getId());
    }

    @Transactional
    public PaymentResponse recordPayment(PaymentRequest request) {
        Landlord landlord = currentLandlord();

        if (request.amount() == null
                || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero");
        }

        // Lock the tenant first. Payments and charge creation both take this
        // lock, so two concurrent payments can't allocate the same outstanding amount.
        Tenant tenant = tenantRepository.findByIdForUpdate(request.tenantId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Tenant not found"));

        Lease lease = leaseRepository.findById(request.leaseId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Lease not found"));

        if (!lease.getTenant().getId().equals(tenant.getId())
                || !ownsLease(lease, landlord.getId())) {
            throw new ResourceNotFoundException("Lease not found");
        }

        if (lease.getStatus() == LeaseStatus.EXPIRED
                || lease.getStatus() == LeaseStatus.TERMINATED) {
            throw new ConflictException(
                    "Cannot accept payment for a terminated or cancelled lease");
        }

        String reference = request.reference();

        if (reference != null && !reference.isBlank()) {
            reference = reference.trim();

            if (paymentRepository.existsByReference(reference)) {
                throw new ConflictException("Payment reference already exists");
            }
        } else {
            reference = null;
        }

        Payment payment = new Payment();
        payment.setTenant(tenant);
        payment.setLease(lease);
        payment.setLandlord(landlord);
        payment.setAmount(request.amount());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setReference(reference);
        payment.setNotes(request.notes());

        payment = paymentRepository.save(payment);

        BigDecimal remaining = payment.getAmount();

        // Allocate payment only to this lease's rent charges.
        List<RentCharge> charges = new ArrayList<>(
                rentChargeRepository.findByLeaseIdOrderByDueDateAsc(lease.getId()));

        // Rent is settled before utilities and other charges.
        charges.sort(Comparator
                .comparing((RentCharge c) -> c.getChargeType() != ChargeType.RENT)
                .thenComparing(RentCharge::getDueDate));

        for (RentCharge charge : charges) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal paid =
                    allocationRepository.sumAllocatedToCharge(charge.getId());

            BigDecimal credited =
                    creditAllocationRepository.sumCreditAppliedToCharge(
                            charge.getId());

            BigDecimal outstanding = charge.getAmount()
                    .subtract(paid)
                    .subtract(credited);

            if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal allocated = remaining.min(outstanding);

            PaymentAllocation allocation = new PaymentAllocation();
            allocation.setPayment(payment);
            allocation.setCharge(charge);
            allocation.setAmountAllocated(allocated);
            allocationRepository.save(allocation);

            remaining = remaining.subtract(allocated);

            BigDecimal newOutstanding = outstanding.subtract(allocated);

            charge.setStatus(
                    newOutstanding.compareTo(BigDecimal.ZERO) == 0
                            ? ChargeStatus.PAID
                            : ChargeStatus.PARTIALLY_PAID);
        }

        // Apply the remaining payment to this lease's deposit only.
        SecurityDeposit deposit = securityDepositRepository
                .findByLeaseId(lease.getId())
                .orElse(null);

        if (remaining.compareTo(BigDecimal.ZERO) > 0 && deposit != null) {
            BigDecimal depositOutstanding = deposit.getAmountRequired()
                    .subtract(deposit.getAmountReceived());

            if (depositOutstanding.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal received = remaining.min(depositOutstanding);

                deposit.setAmountReceived(
                        deposit.getAmountReceived().add(received));

                deposit.setStatus(
                        deposit.getAmountReceived()
                                .compareTo(deposit.getAmountRequired()) >= 0
                                ? DepositStatus.HELD
                                : DepositStatus.PENDING);

                if (deposit.getStatus() == DepositStatus.HELD
                        && deposit.getReceivedAt() == null) {
                    deposit.setReceivedAt(LocalDateTime.now());
                }

                DepositTransaction transaction = new DepositTransaction();
                transaction.setDeposit(deposit);
                transaction.setTransactionType(
                        DepositTransactionType.RECEIPT);
                transaction.setAmount(received);
                transaction.setReference(payment.getReference());
                transaction.setNotes(
                        "Deposit receipt recorded from payment ID "
                                + payment.getId());

                depositTransactionRepository.save(transaction);
                remaining = remaining.subtract(received);
            }
        }

        // Confirm the payment to the tenant. This is queued in the same
        // transaction, so it only exists if the payment commits.
        notificationService.notifyTenant(
                tenant,
                lease,
                NotificationType.PAYMENT_RECEIVED,
                NotificationTemplates.paymentReceivedSubject(),
                NotificationTemplates.paymentReceivedBody(
                        tenant.getFirstName(),
                        payment.getAmount().toPlainString(),
                        lease.getUnit().getUnitNumber(),
                        payment.getPaymentDate().toLocalDate(),
                        payment.getReference()));

        // Activate only the selected lease when its deposit and first rent
        // charge have both been fully paid.
        if (lease.getStatus() == LeaseStatus.PENDING_PAYMENT
                && deposit != null
                && deposit.getAmountReceived()
                        .compareTo(deposit.getAmountRequired()) >= 0
                && charges.stream().anyMatch(c -> c.getChargeType() == ChargeType.RENT)) {

            RentCharge initialCharge = charges.stream()
                    .filter(c -> c.getChargeType() == ChargeType.RENT)
                    .findFirst()
                    .orElseThrow();

            BigDecimal rentPaid =
                    allocationRepository.sumAllocatedToCharge(
                            initialCharge.getId());

            BigDecimal rentCredited =
                    creditAllocationRepository.sumCreditAppliedToCharge(
                            initialCharge.getId());

            BigDecimal rentOutstanding = initialCharge.getAmount()
                    .subtract(rentPaid)
                    .subtract(rentCredited);

            if (rentOutstanding.compareTo(BigDecimal.ZERO) <= 0) {
                lease.setStatus(LeaseStatus.ACTIVE);
                lease.getUnit().setStatus(UnitStatus.OCCUPIED);

                notificationService.notifyTenant(
                        tenant,
                        lease,
                        NotificationType.TENANT_ACTIVATED,
                        NotificationTemplates.tenantActivatedSubject(),
                        NotificationTemplates.tenantActivatedBody(
                                tenant.getFirstName(),
                                lease.getUnit().getUnitNumber()));

            }
        }

        // Excess becomes credit tied to this landlord and this lease.
        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            TenantCredit credit = new TenantCredit();
            credit.setTenant(tenant);
            credit.setLandlord(landlord);
            credit.setLease(lease);
            credit.setSourcePayment(payment);
            credit.setOriginalAmount(remaining);
            credit.setRemainingAmount(remaining);
            credit.setStatus(CreditStatus.AVAILABLE);

            tenantCreditRepository.save(credit);
        }

        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getTenantPayments(Long tenantId) {
        Landlord landlord = currentLandlord();

        boolean hasLease =
                leaseRepository.existsByTenantIdAndUnitPropertyLandlordId(
                        tenantId, landlord.getId());

        if (!hasLease) {
            throw new ResourceNotFoundException("Tenant not found");
        }

        return paymentRepository
                .findByTenantIdAndLandlordIdOrderByPaymentDateDesc(
                        tenantId, landlord.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(Long paymentId) {
        Landlord landlord = currentLandlord();

        Payment payment = paymentRepository
                .findByIdAndLandlordId(paymentId, landlord.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        return toResponse(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPropertyPayments(Long propertyId) {
        Landlord landlord = currentLandlord();

        return paymentRepository
                .findByLeaseUnitPropertyIdAndLandlordIdOrderByPaymentDateDesc(
                        propertyId, landlord.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

}

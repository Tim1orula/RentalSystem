package com.example.rental.service;

import com.example.rental.dto.*;
import com.example.rental.entity.*;
import com.example.rental.exception.ResourceNotFoundException;
import com.example.rental.repository.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SecurityDepositService {

    private final SecurityDepositRepository depositRepository;
    private final DepositTransactionRepository transactionRepository;
    private final LeaseRepository leaseRepository;
    private final LandlordRepository landlordRepository;
    private final RentChargeRepository rentChargeRepository;

    public SecurityDepositService(
            SecurityDepositRepository depositRepository,
            DepositTransactionRepository transactionRepository,
            LeaseRepository leaseRepository,
            LandlordRepository landlordRepository,
            RentChargeRepository rentChargeRepository) {

        this.depositRepository = depositRepository;
        this.transactionRepository = transactionRepository;
        this.leaseRepository = leaseRepository;
        this.landlordRepository = landlordRepository;
        this.rentChargeRepository = rentChargeRepository;
    }

    private Landlord currentLandlord() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return landlordRepository
                .findByUserUsername(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Landlord profile not found"));
    }

    private SecurityDeposit getOwnedDeposit(Long depositId) {
        Long landlordId = currentLandlord().getId();

        SecurityDeposit deposit = depositRepository.findById(depositId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Security deposit not found"));

        Long ownerId = deposit.getLease()
                .getUnit()
                .getProperty()
                .getLandlord()
                .getId();

        if (!ownerId.equals(landlordId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You cannot access this security deposit");
        }

        return deposit;
    }

    private BigDecimal sum(
            SecurityDeposit deposit,
            DepositTransactionType type) {

        BigDecimal result = transactionRepository
                .sumByDepositAndType(deposit.getId(), type);

        return result == null ? BigDecimal.ZERO : result;
    }

    private BigDecimal balance(SecurityDeposit deposit) {
        return deposit.getAmountReceived()
                .subtract(sum(deposit, DepositTransactionType.DEDUCTION))
                .subtract(sum(deposit, DepositTransactionType.REFUND));
    }

    private SecurityDepositResponse toResponse(
            SecurityDeposit deposit) {

        Tenant tenant = deposit.getLease().getTenant();

        return new SecurityDepositResponse(
                deposit.getId(),
                deposit.getLease().getId(),
                tenant.getId(),
                tenant.getFirstName() + " " + tenant.getLastName(),
                deposit.getAmountRequired(),
                deposit.getAmountReceived(),
                balance(deposit),
                deposit.getStatus(),
                deposit.getReceivedAt()
        );
    }

    private DepositTransactionResponse toTransactionResponse(
            DepositTransaction transaction) {

        return new DepositTransactionResponse(
                transaction.getId(),
                transaction.getDeposit().getId(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getTransactionDate(),
                transaction.getRelatedCharge() == null
                        ? null
                        : transaction.getRelatedCharge().getId(),
                transaction.getReference(),
                transaction.getNotes()
        );
    }

    @Transactional(readOnly = true)
    public SecurityDepositResponse getByLease(Long leaseId) {
        Long landlordId = currentLandlord().getId();

        Lease lease = leaseRepository.findById(leaseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Lease not found"));

        if (!lease.getUnit().getProperty().getLandlord()
                .getId().equals(landlordId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You cannot access this lease");
        }

        SecurityDeposit deposit = depositRepository
                .findByLeaseId(leaseId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Security deposit not found for this lease"));

        return toResponse(deposit);
    }

    @Transactional(readOnly = true)
    public SecurityDepositResponse getById(Long depositId) {
        return toResponse(getOwnedDeposit(depositId));
    }

    @Transactional(readOnly = true)
    public List<DepositTransactionResponse> getTransactions(
            Long depositId) {

        SecurityDeposit deposit = getOwnedDeposit(depositId);

        return transactionRepository
                .findByDepositIdOrderByTransactionDateDesc(deposit.getId())
                .stream()
                .map(this::toTransactionResponse)
                .toList();
    }

    @Transactional
    public SecurityDepositResponse recordReceipt(
            Long depositId,
            DepositReceiptRequest request) {

        SecurityDeposit deposit = getOwnedDeposit(depositId);

        if (deposit.getStatus() == DepositStatus.SETTLED
                || deposit.getStatus() == DepositStatus.REFUNDED
                || deposit.getStatus() == DepositStatus.PARTIALLY_REFUNDED) {
            throw new IllegalStateException(
                    "Cannot receive money for a settled deposit");
        }

        BigDecimal newTotal = deposit.getAmountReceived()
                .add(request.amount());

        if (newTotal.compareTo(deposit.getAmountRequired()) > 0) {
            throw new IllegalArgumentException(
                    "Receipt exceeds the required deposit amount");
        }

        deposit.setAmountReceived(newTotal);

        if (newTotal.compareTo(deposit.getAmountRequired()) == 0) {
            deposit.setStatus(DepositStatus.HELD);
        } else {
            deposit.setStatus(DepositStatus.PENDING);
        }

        if (deposit.getReceivedAt() == null) {
            deposit.setReceivedAt(LocalDateTime.now());
        }

        depositRepository.save(deposit);

        saveTransaction(
                deposit,
                DepositTransactionType.RECEIPT,
                request.amount(),
                null,
                request.reference(),
                request.notes()
        );

        return toResponse(deposit);
    }

    @Transactional
    public SecurityDepositResponse recordDeduction(
            Long depositId,
            DepositDeductionRequest request) {

        SecurityDeposit deposit = getOwnedDeposit(depositId);

        if (deposit.getStatus() != DepositStatus.HELD) {
            throw new IllegalStateException("Only a fully received deposit can be deducted");
        }

        if (request.amount().compareTo(balance(deposit)) > 0) {
            throw new IllegalArgumentException(
                    "Deduction exceeds the available deposit balance");
        }

        RentCharge relatedCharge = null;

        if (request.relatedChargeId() != null) {
            relatedCharge = rentChargeRepository
                    .findById(request.relatedChargeId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Rent charge not found"));

            if (!relatedCharge.getLease().getId()
                    .equals(deposit.getLease().getId())) {
                throw new IllegalArgumentException(
                        "Rent charge must belong to the same lease");
            }
        }

        saveTransaction(
                deposit,
                DepositTransactionType.DEDUCTION,
                request.amount(),
                relatedCharge,
                request.reference(),
                request.notes()
        );

        if (balance(deposit).compareTo(BigDecimal.ZERO) == 0) {
            deposit.setStatus(DepositStatus.SETTLED);
            depositRepository.save(deposit);
        }

        return toResponse(deposit);
    }

    @Transactional
    public SecurityDepositResponse recordRefund(
            Long depositId,
            DepositRefundRequest request) {

        SecurityDeposit deposit = getOwnedDeposit(depositId);

        if (deposit.getStatus() == DepositStatus.PENDING
                || deposit.getStatus() == DepositStatus.REFUNDED
                || deposit.getStatus() == DepositStatus.SETTLED) {
            throw new IllegalStateException(
                    "This deposit is not eligible for a refund");
        }

        if (request.amount().compareTo(balance(deposit)) > 0) {
            throw new IllegalArgumentException(
                    "Refund exceeds the available deposit balance");
        }

        saveTransaction(
                deposit,
                DepositTransactionType.REFUND,
                request.amount(),
                null,
                request.reference(),
                request.notes()
        );

        BigDecimal remaining = balance(deposit);

        if (remaining.compareTo(BigDecimal.ZERO) == 0) {
            deposit.setStatus(DepositStatus.REFUNDED);
        } else {
            deposit.setStatus(DepositStatus.PARTIALLY_REFUNDED);
        }

        depositRepository.save(deposit);

        return toResponse(deposit);
    }

    private void saveTransaction(
            SecurityDeposit deposit,
            DepositTransactionType type,
            BigDecimal amount,
            RentCharge relatedCharge,
            String reference,
            String notes) {

        DepositTransaction transaction = new DepositTransaction();

        transaction.setDeposit(deposit);
        transaction.setTransactionType(type);
        transaction.setAmount(amount);
        transaction.setRelatedCharge(relatedCharge);
        transaction.setReference(reference);
        transaction.setNotes(notes);
        transaction.setTransactionDate(LocalDateTime.now());

        transactionRepository.save(transaction);
    }
}
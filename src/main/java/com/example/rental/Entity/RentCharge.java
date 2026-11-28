package com.example.rental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "rent_charges")
public class RentCharge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lease_id", nullable = false)
    private Lease lease;

    @Column(nullable = false)
    private LocalDate periodStart;

    @Column(nullable = false)
    private LocalDate periodEnd;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ChargeStatus status = ChargeStatus.UNPAID;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Existing rows created before this field existed are read as RENT.
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ChargeType chargeType = ChargeType.RENT;

    @Column(length = 150)
    private String description;

    // When the last overdue reminder was sent, so tenants are not reminded every day.
    private LocalDateTime lastReminderAt;

    @OneToMany(mappedBy = "charge")
    private List<PaymentAllocation> paymentAllocations = new ArrayList<>();

    @OneToMany(mappedBy = "charge")
    private List<CreditAllocation> creditAllocations = new ArrayList<>();

    @OneToMany(mappedBy = "relatedCharge")
    private List<DepositTransaction> depositTransactions = new ArrayList<>();

    public RentCharge() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Lease getLease() { return lease; }
    public void setLease(Lease lease) { this.lease = lease; }
  
    public LocalDate getPeriodStart() { return periodStart; }
    public void setPeriodStart(LocalDate periodStart) { this.periodStart = periodStart; }
    public LocalDate getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(LocalDate periodEnd) { this.periodEnd = periodEnd; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public ChargeStatus getStatus() { return status; }
    public void setStatus(ChargeStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<PaymentAllocation> getPaymentAllocations() { return paymentAllocations; }
    public void setPaymentAllocations(List<PaymentAllocation> paymentAllocations) { this.paymentAllocations = paymentAllocations; }
    public List<CreditAllocation> getCreditAllocations() { return creditAllocations; }
    public void setCreditAllocations(List<CreditAllocation> creditAllocations) { this.creditAllocations = creditAllocations; }
    public List<DepositTransaction> getDepositTransactions() { return depositTransactions; }
    public void setDepositTransactions(List<DepositTransaction> depositTransactions) { this.depositTransactions = depositTransactions; }

    public ChargeType getChargeType() {
        return chargeType == null ? ChargeType.RENT : chargeType;
    }
    public void setChargeType(ChargeType chargeType) { this.chargeType = chargeType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }


    public LocalDateTime getLastReminderAt() { return lastReminderAt; }
    public void setLastReminderAt(LocalDateTime lastReminderAt) { this.lastReminderAt = lastReminderAt; }
}

package com.example.rental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "deposit_transactions")
public class DepositTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "deposit_id", nullable = false)
    private SecurityDeposit deposit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DepositTransactionType transactionType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime transactionDate = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "related_charge_id")
    private RentCharge relatedCharge;

    @Column(length = 150)
    private String reference;

    @Column(columnDefinition = "TEXT")
    private String notes;

    public DepositTransaction() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public SecurityDeposit getDeposit() { return deposit; }
    public void setDeposit(SecurityDeposit deposit) { this.deposit = deposit; }
    public DepositTransactionType getTransactionType() { return transactionType; }
    public void setTransactionType(DepositTransactionType transactionType) { this.transactionType = transactionType; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }
    public RentCharge getRelatedCharge() { return relatedCharge; }
    public void setRelatedCharge(RentCharge relatedCharge) { this.relatedCharge = relatedCharge; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}

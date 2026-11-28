package com.example.rental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "security_deposits",
       uniqueConstraints = @UniqueConstraint(name = "uk_deposit_lease", columnNames = "lease_id"))
public class SecurityDeposit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lease_id", nullable = false, unique = true)
    private Lease lease;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountRequired;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountReceived = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DepositStatus status = DepositStatus.PENDING;

    private LocalDateTime receivedAt;

    @OneToMany(mappedBy = "deposit")
    private List<DepositTransaction> transactions = new ArrayList<>();

    public SecurityDeposit() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Lease getLease() { return lease; }
    public void setLease(Lease lease) { this.lease = lease; }
    public BigDecimal getAmountRequired() { return amountRequired; }
    public void setAmountRequired(BigDecimal amountRequired) { this.amountRequired = amountRequired; }
    public BigDecimal getAmountReceived() { return amountReceived; }
    public void setAmountReceived(BigDecimal amountReceived) { this.amountReceived = amountReceived; }
    public DepositStatus getStatus() { return status; }
    public void setStatus(DepositStatus status) { this.status = status; }
    public LocalDateTime getReceivedAt() { return receivedAt; }
    public void setReceivedAt(LocalDateTime receivedAt) { this.receivedAt = receivedAt; }
    public List<DepositTransaction> getTransactions() { return transactions; }
    public void setTransactions(List<DepositTransaction> transactions) { this.transactions = transactions; }
}

package com.example.rental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "credit_allocations")
public class CreditAllocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "credit_id", nullable = false)
    private TenantCredit credit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "charge_id", nullable = false)
    private RentCharge charge;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountApplied;

    @Column(nullable = false)
    private LocalDateTime appliedAt = LocalDateTime.now();

    public CreditAllocation() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TenantCredit getCredit() { return credit; }
    public void setCredit(TenantCredit credit) { this.credit = credit; }
    public RentCharge getCharge() { return charge; }
    public void setCharge(RentCharge charge) { this.charge = charge; }
    public BigDecimal getAmountApplied() { return amountApplied; }
    public void setAmountApplied(BigDecimal amountApplied) { this.amountApplied = amountApplied; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }
}

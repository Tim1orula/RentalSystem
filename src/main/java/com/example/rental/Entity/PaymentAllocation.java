package com.example.rental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;

@Entity
@Table(name = "payment_allocations")
public class PaymentAllocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "payment_id", nullable = false)
    private Payment payment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "charge_id", nullable = false)
    private RentCharge charge;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amountAllocated;

    @Column(nullable = false)
    private LocalDateTime allocatedAt = LocalDateTime.now();

    public PaymentAllocation() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }
    public RentCharge getCharge() { return charge; }
    public void setCharge(RentCharge charge) { this.charge = charge; }
    public BigDecimal getAmountAllocated() { return amountAllocated; }
    public void setAmountAllocated(BigDecimal amountAllocated) { this.amountAllocated = amountAllocated; }
    public LocalDateTime getAllocatedAt() { return allocatedAt; }
    public void setAllocatedAt(LocalDateTime allocatedAt) { this.allocatedAt = allocatedAt; }
}

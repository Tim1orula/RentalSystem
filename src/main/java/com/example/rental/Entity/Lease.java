package com.example.rental.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;


@Entity
@Table(name = "leases")
public class Lease {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "unit_id", nullable = false)
    private Unit unit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal rentAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RentFrequency rentFrequency;

    @Column(length = 100)
    private String dueDayOrRule;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal depositRequired;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private LeaseStatus status = LeaseStatus.PENDING_PAYMENT;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime terminatedAt;

    @OneToMany(mappedBy = "lease")
    private List<RentCharge> rentCharges = new ArrayList<>();

    @OneToOne(mappedBy = "lease")
    private SecurityDeposit securityDeposit;

    @OneToMany(mappedBy = "lease")
    private List<Notification> notifications = new ArrayList<>();

    public Lease() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Unit getUnit() { return unit; }
    public void setUnit(Unit unit) { this.unit = unit; }
    public Tenant getTenant() { return tenant; }
    public void setTenant(Tenant tenant) { this.tenant = tenant; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public BigDecimal getRentAmount() { return rentAmount; }
    public void setRentAmount(BigDecimal rentAmount) { this.rentAmount = rentAmount; }
    public RentFrequency getRentFrequency() { return rentFrequency; }
    public void setRentFrequency(RentFrequency rentFrequency) { this.rentFrequency = rentFrequency; }
    public String getDueDayOrRule() { return dueDayOrRule; }
    public void setDueDayOrRule(String dueDayOrRule) { this.dueDayOrRule = dueDayOrRule; }
    public BigDecimal getDepositRequired() { return depositRequired; }
    public void setDepositRequired(BigDecimal depositRequired) { this.depositRequired = depositRequired; }
    public LeaseStatus getStatus() { return status; }
    public void setStatus(LeaseStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getTerminatedAt() { return terminatedAt; }
    public void setTerminatedAt(LocalDateTime terminatedAt) { this.terminatedAt = terminatedAt; }
    public List<RentCharge> getRentCharges() { return rentCharges; }
    public void setRentCharges(List<RentCharge> rentCharges) { this.rentCharges = rentCharges; }
    public SecurityDeposit getSecurityDeposit() { return securityDeposit; }
    public void setSecurityDeposit(SecurityDeposit securityDeposit) { this.securityDeposit = securityDeposit; }
    public List<Notification> getNotifications() { return notifications; }
    public void setNotifications(List<Notification> notifications) { this.notifications = notifications; }
}

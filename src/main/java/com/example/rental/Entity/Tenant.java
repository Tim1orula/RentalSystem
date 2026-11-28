package com.example.rental.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name ="tenants")
public class Tenant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 150,unique=true,nullable=false)
    private String email;

    @Column(length = 50)
    private String nationalId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TenantStatus status = TenantStatus.ACTIVE;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Tenant sign-in. Null until the tenant activates their account.
    @Column(length = 255)
    private String passwordHash;

    private LocalDateTime accountActivatedAt;

    @OneToMany(mappedBy = "tenant")
    private List<Lease> leases = new ArrayList<>();

    @OneToMany(mappedBy = "tenant")
    private List<Payment> payments = new ArrayList<>();

    @OneToMany(mappedBy = "tenant")
    private List<TenantCredit> credits = new ArrayList<>();

    @OneToMany(mappedBy = "tenant")
    private List<Notification> notifications = new ArrayList<>();

    @OneToMany(mappedBy = "tenant")
    private List<MaintenanceRequest> maintenanceRequests = new ArrayList<>();
  
    public Tenant() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public LocalDateTime getAccountActivatedAt() { return accountActivatedAt; }
    public void setAccountActivatedAt(LocalDateTime accountActivatedAt) { this.accountActivatedAt = accountActivatedAt; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getNationalId() { return nationalId; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }
    public TenantStatus getStatus() { return status; }
    public void setStatus(TenantStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<Lease> getLeases() { return leases; }
    public void setLeases(List<Lease> leases) { this.leases = leases; }
    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }
    public List<TenantCredit> getCredits() { return credits; }
    public void setCredits(List<TenantCredit> credits) { this.credits = credits; }
    public List<Notification> getNotifications() { return notifications; }
    public void setNotifications(List<Notification> notifications) { this.notifications = notifications; }
    public List<MaintenanceRequest> getMaintenanceRequests() { return maintenanceRequests; }
    public void setMaintenanceRequests(List<MaintenanceRequest> maintenanceRequests) { this.maintenanceRequests = maintenanceRequests; }
}

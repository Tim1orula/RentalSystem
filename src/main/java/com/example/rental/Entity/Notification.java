package com.example.rental.entity;

import com.example.rental.notification.NotificationErrorCode;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * One outgoing message to a tenant, stored before it is sent (transactional
 * outbox). The row is written in the same transaction as the business event
 * that caused it, so a message is never sent for a rolled-back payment and
 * a committed payment is never silently missing its notification.
 */
@Entity
@Table(
    name = "notifications",
    indexes = {
        @Index(name = "idx_notifications_dispatch", columnList = "status, next_attempt_at"),
        @Index(name = "idx_notifications_tenant_created", columnList = "tenant_id, created_at")
    }
)
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Null for alerts sent to landlords, which go to an email address rather than a tenant.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = true)
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lease_id")
    private Lease lease;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private NotificationType notificationType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationChannel channel = NotificationChannel.SMS;

    @Column(nullable = false, length = 255)
    private String recipient;

    @Column(length = 200)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String messageBody;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationStatus status = NotificationStatus.PENDING;

    /** Number of send attempts started so far. */
    @Column(nullable = false)
    private int attempts = 0;

    /** Earliest time the dispatcher may try (or retry) this message. */
    @Column(nullable = false)
    private LocalDateTime nextAttemptAt = LocalDateTime.now();

    /**
     * While a dispatcher holds this message it is SENDING until this time.
     * If a worker dies mid-send, the message becomes due again after it.
     */
    private LocalDateTime claimedUntil;

    @Column(length = 500)
    private String lastError;

    /** Why the most recent attempt failed. Null once the message is sent. */
    @Enumerated(EnumType.STRING)
    @Column(length = 40)
    private NotificationErrorCode lastErrorCode;

    /** HTTP status the provider returned for the most recent failure, when there was one. */
    private Integer lastHttpStatus;

    @Column(length = 150)
    private String providerReference;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime sentAt;

    public Notification() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Tenant getTenant() { return tenant; }
    public void setTenant(Tenant tenant) { this.tenant = tenant; }
    public Lease getLease() { return lease; }
    public void setLease(Lease lease) { this.lease = lease; }
    public NotificationType getNotificationType() { return notificationType; }
    public void setNotificationType(NotificationType notificationType) { this.notificationType = notificationType; }
    public NotificationChannel getChannel() { return channel; }
    public void setChannel(NotificationChannel channel) { this.channel = channel; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getMessageBody() { return messageBody; }
    public void setMessageBody(String messageBody) { this.messageBody = messageBody; }
    public NotificationStatus getStatus() { return status; }
    public void setStatus(NotificationStatus status) { this.status = status; }
    public int getAttempts() { return attempts; }
    public void setAttempts(int attempts) { this.attempts = attempts; }
    public LocalDateTime getNextAttemptAt() { return nextAttemptAt; }
    public void setNextAttemptAt(LocalDateTime nextAttemptAt) { this.nextAttemptAt = nextAttemptAt; }
    public LocalDateTime getClaimedUntil() { return claimedUntil; }
    public void setClaimedUntil(LocalDateTime claimedUntil) { this.claimedUntil = claimedUntil; }
    public String getLastError() { return lastError; }
    public void setLastError(String lastError) { this.lastError = lastError; }
    public NotificationErrorCode getLastErrorCode() { return lastErrorCode; }
    public void setLastErrorCode(NotificationErrorCode lastErrorCode) { this.lastErrorCode = lastErrorCode; }
    public Integer getLastHttpStatus() { return lastHttpStatus; }
    public void setLastHttpStatus(Integer lastHttpStatus) { this.lastHttpStatus = lastHttpStatus; }
    public String getProviderReference() { return providerReference; }
    public void setProviderReference(String providerReference) { this.providerReference = providerReference; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
}

package com.example.rental.notification;

import com.example.rental.entity.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Queues notifications. Call these inside the business transaction, so a message only
 * exists if the change it describes commits. Nothing is sent here: NotificationDispatcher
 * delivers the queued rows afterwards.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository repository;
    private final Set<NotificationChannel> enabledChannels = EnumSet.noneOf(NotificationChannel.class);

    public NotificationService(NotificationRepository repository, List<NotificationSender> senders) {
        this.repository = repository;
        senders.forEach(sender -> enabledChannels.add(sender.channel()));

        if (enabledChannels.isEmpty()) {
            log.warn("No notification channel is enabled. Messages will not be sent until one is configured.");
        }
    }

    /**
     * Queues the message on every enabled channel the tenant has a contact for.
     * Messages are never logged, because some carry private links.
     *
     * @return number of notifications queued
     */
    @Transactional
    public int notifyTenant(Tenant tenant, Lease lease, NotificationType type, String subject, String body) {
        int queued = 0;
        for (NotificationChannel channel : enabledChannels) {
            String recipient = channel == NotificationChannel.SMS ? tenant.getPhone() : tenant.getEmail();
            if (isBlank(recipient)) {
                continue;
            }
            queue(channel, recipient.trim(), tenant, lease, type, subject, body);
            queued++;
        }
        log.info("Queued {} {} notification(s) for tenant {}", queued, type, tenant.getId());
        return queued;
    }

    /** Email only. Used for password reset links, which should not go by text message. */
    @Transactional
    public boolean notifyTenantByEmail(Tenant tenant, NotificationType type, String subject, String body) {
        if (!enabledChannels.contains(NotificationChannel.EMAIL) || isBlank(tenant.getEmail())) {
            return false;
        }
        queue(NotificationChannel.EMAIL, tenant.getEmail().trim(), tenant, null, type, subject, body);
        return true;
    }

    /** Email to a landlord. Landlords have no tenant record, so the message has no tenant. */
    @Transactional
    public boolean notifyLandlord(Landlord landlord, NotificationType type, String subject, String body) {
        return notifyEmailAddress(landlord.getUser().getEmail(), type, subject, body);
    }

    /** Email to any address. Used for landlord password reset links. */
    @Transactional
    public boolean notifyEmailAddress(String email, NotificationType type, String subject, String body) {
        if (!enabledChannels.contains(NotificationChannel.EMAIL) || isBlank(email)) {
            return false;
        }
        queue(NotificationChannel.EMAIL, email.trim(), null, null, type, subject, body);
        return true;
    }

    private void queue(NotificationChannel channel, String recipient, Tenant tenant, Lease lease,
            NotificationType type, String subject, String body) {
        Notification notification = new Notification();
        notification.setTenant(tenant);
        notification.setLease(lease);
        notification.setNotificationType(type);
        notification.setChannel(channel);
        notification.setRecipient(recipient);
        notification.setSubject(subject);
        notification.setMessageBody(body);
        notification.setStatus(NotificationStatus.PENDING);
        repository.save(notification);
        log.info("Queued {} notification via {}", type, channel);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

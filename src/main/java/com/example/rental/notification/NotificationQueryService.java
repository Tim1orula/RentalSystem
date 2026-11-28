package com.example.rental.notification;

import com.example.rental.dto.NotificationResponse;
import com.example.rental.entity.Landlord;
import com.example.rental.entity.Notification;
import com.example.rental.entity.NotificationStatus;
import com.example.rental.exception.ConflictException;
import com.example.rental.exception.ResourceNotFoundException;
import com.example.rental.repository.LandlordRepository;
import com.example.rental.repository.LeaseRepository;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationQueryService {

    private final NotificationRepository notificationRepository;
    private final LeaseRepository leaseRepository;
    private final LandlordRepository landlordRepository;
    private final NotificationOutbox outbox;

    public NotificationQueryService(
            NotificationRepository notificationRepository,
            LeaseRepository leaseRepository,
            LandlordRepository landlordRepository,
            NotificationOutbox outbox) {
        this.notificationRepository = notificationRepository;
        this.leaseRepository = leaseRepository;
        this.landlordRepository = landlordRepository;
        this.outbox = outbox;
    }

    /** Lists recent notifications for a tenant, if this landlord has a lease with them. */
    @Transactional(readOnly = true)
    public List<NotificationResponse> forTenant(Long tenantId) {
        ensureOwnsTenant(tenantId);
        return notificationRepository.findTop50ByTenantIdOrderByCreatedAtDesc(tenantId)
                .stream()
                .map(n -> new NotificationResponse(
                        n.getId(),
                        n.getNotificationType(),
                        n.getChannel(),
                        n.getStatus(),
                        n.getAttempts(),
                        n.getLastError(),
                        n.getLastErrorCode(),
                        n.getLastHttpStatus(),
                        n.getCreatedAt(),
                        n.getSentAt()))
                .toList();
    }

    /** Sends a failed message again. Messages that contained a private link cannot be resent. */
    @Transactional
    public void retry(Long tenantId, Long notificationId) {
        ensureOwnsTenant(tenantId);

        Notification notification = notificationRepository.findById(notificationId)
                .filter(n -> n.getTenant() != null && tenantId.equals(n.getTenant().getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));

        if (notification.getStatus() != NotificationStatus.FAILED) {
            throw new ConflictException("Only failed messages can be sent again.");
        }
        if (notification.getMessageBody() != null && notification.getMessageBody().contains("token=[redacted]")) {
            throw new ConflictException("This message contained a private link and can't be sent again.");
        }
        outbox.requeue(notificationId);
    }

    private void ensureOwnsTenant(Long tenantId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Landlord landlord = landlordRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Landlord profile not found"));

        if (!leaseRepository.existsByTenantIdAndUnitPropertyLandlordId(tenantId, landlord.getId())) {
            throw new ResourceNotFoundException("Tenant not found");
        }
    }
}

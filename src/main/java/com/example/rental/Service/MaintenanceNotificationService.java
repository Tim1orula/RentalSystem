package com.example.rental.service;

import com.example.rental.dto.MaintenanceLinkResponse;
import com.example.rental.entity.Lease;
import com.example.rental.entity.NotificationType;
import com.example.rental.notification.NotificationService;
import com.example.rental.notification.NotificationTemplates;

import org.springframework.stereotype.Service;

/**
 * Delivers a tenant's maintenance link as an SMS/email notification.
 * The link is never written to the logs.
 */
@Service
public class MaintenanceNotificationService {

    private final NotificationService notificationService;

    public MaintenanceNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void sendMaintenanceLink(Lease lease, MaintenanceLinkResponse link) {
        String body = NotificationTemplates.maintenanceLinkBody(
                lease.getTenant().getFirstName(),
                lease.getUnit().getUnitNumber(),
                link.link(),
                link.expiresAt().toLocalDate());

        notificationService.notifyTenant(
                lease.getTenant(),
                lease,
                NotificationType.MAINTENANCE_LINK,
                NotificationTemplates.maintenanceLinkSubject(),
                body);
    }
}

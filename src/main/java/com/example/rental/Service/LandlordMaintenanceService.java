package com.example.rental.service;

import com.example.rental.dto.MaintenanceResponse;
import com.example.rental.dto.MaintenanceStatusRequest;
import com.example.rental.entity.*;
import com.example.rental.exception.ResourceNotFoundException;
import com.example.rental.repository.LandlordRepository;
import com.example.rental.repository.MaintenanceRequestRepository;
import com.example.rental.notification.NotificationService;
import com.example.rental.notification.NotificationTemplates;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LandlordMaintenanceService {

    private final MaintenanceRequestRepository requestRepository;
    private final LandlordRepository landlordRepository;
    private final NotificationService notifications;

    public LandlordMaintenanceService(
            MaintenanceRequestRepository requestRepository,
            LandlordRepository landlordRepository,
            NotificationService notifications) {
        this.notifications = notifications;
        this.requestRepository = requestRepository;
        this.landlordRepository = landlordRepository;
    }

    @Transactional(readOnly = true)
    public List<MaintenanceResponse> getAllForLandlord() {
        Long landlordId = currentLandlordId();
        return requestRepository
                .findByUnitPropertyLandlordIdOrderByReportedAtDesc(landlordId)
                .stream()
                .map(this::toResponse)
                .toList();
    }
    @Transactional
    public MaintenanceResponse updateStatus(
            Long requestId, MaintenanceStatusRequest request) {
        Long landlordId = currentLandlordId();

        MaintenanceRequest existing = requestRepository
                .findByIdAndUnitPropertyLandlordId(requestId, landlordId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Maintenance request not found"));

        MaintenanceStatus previous = existing.getStatus();
        existing.setStatus(request.status());
        if (existing.getTenant() != null && previous != request.status()) {
            notifications.notifyTenant(
                    existing.getTenant(),
                    null,
                    NotificationType.MAINTENANCE_UPDATE,
                    NotificationTemplates.maintenanceUpdateSubject(),
                    NotificationTemplates.maintenanceUpdateBody(
                            existing.getTenant().getFirstName(),
                            existing.getTitle(),
                            request.status().name().replace('_', ' ').toLowerCase()));
        }

        if (request.status() == MaintenanceStatus.RESOLVED) {
            if (existing.getResolvedAt() == null) {
                existing.setResolvedAt(LocalDateTime.now());
            }
        } else {
            existing.setResolvedAt(null);
        }

        if (request.cost() != null) {
            existing.setCost(request.cost());
        }

        return toResponse(existing);
    }

    private Long currentLandlordId() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return landlordRepository.findByUserUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Landlord not found."))
                .getId();
    }

    private MaintenanceResponse toResponse(MaintenanceRequest r) {
        Unit unit = r.getUnit();
        Property property = unit.getProperty();
        Tenant tenant = r.getTenant();

        return new MaintenanceResponse(
                r.getId(),
                unit.getId(),
                unit.getUnitNumber(),
                property.getId(),
                property.getName(),
                tenant == null ? null : tenant.getId(),
                tenant == null ? null
                        : tenant.getFirstName() + " " + tenant.getLastName(),
                r.getTitle(),
                r.getDescription(),
                r.getStatus(),
                r.getReportedAt(),
                r.getResolvedAt(),
                r.getCost()
        );
    }
}

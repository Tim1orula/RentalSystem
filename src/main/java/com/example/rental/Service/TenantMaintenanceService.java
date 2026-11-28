package com.example.rental.service;

import com.example.rental.dto.TenantMaintenanceRequest;
import com.example.rental.dto.TenantMaintenanceResponse;
import com.example.rental.entity.*;
import com.example.rental.exception.ConflictException;
import com.example.rental.exception.ResourceNotFoundException;
import com.example.rental.repository.MaintenanceRequestRepository;
import com.example.rental.repository.TenantRepository;
import com.example.rental.notification.NotificationService;
import com.example.rental.notification.NotificationTemplates;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Maintenance requests raised by a tenant from their own dashboard.
@Service
public class TenantMaintenanceService {

    private final MaintenanceRequestRepository requests;
    private final TenantRepository tenants;
    private final NotificationService notifications;

    public TenantMaintenanceService(MaintenanceRequestRepository requests, TenantRepository tenants,
            NotificationService notifications) {
        this.requests = requests;
        this.tenants = tenants;
        this.notifications = notifications;
    }

    @Transactional
    public TenantMaintenanceResponse submit(Long tenantId, TenantMaintenanceRequest dto) {
        Tenant tenant = tenants.findById(tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        Lease lease = tenant.getLeases().stream()
                .filter(l -> l.getStatus() == LeaseStatus.ACTIVE)
                .findFirst()
                .orElseThrow(() -> new ConflictException("You have no active lease to report a problem for"));

        String title = dto.title().trim();
        boolean duplicate = requests.existsByUnitIdAndTenantIdAndTitleIgnoreCaseAndReportedAtAfter(
                lease.getUnit().getId(), tenantId, title, LocalDateTime.now().minusHours(24));
        if (duplicate) {
            throw new ConflictException("A similar maintenance request was submitted within the last 24 hours");
        }

        MaintenanceRequest request = new MaintenanceRequest();
        request.setUnit(lease.getUnit());
        request.setTenant(tenant);
        request.setTitle(title);
        request.setDescription(dto.description() == null ? null : dto.description().trim());
        request.setStatus(MaintenanceStatus.OPEN);
        MaintenanceRequest saved = requests.save(request);
        notifications.notifyLandlord(
                lease.getUnit().getProperty().getLandlord(),
                NotificationType.TENANT_REPORT,
                NotificationTemplates.reportedProblemSubject(),
                NotificationTemplates.reportedProblemBody(
                        tenant.getFirstName() + " " + tenant.getLastName(),
                        lease.getUnit().getUnitNumber(),
                        title));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TenantMaintenanceResponse> forTenant(Long tenantId) {
        return requests.findByTenantIdOrderByReportedAtDesc(tenantId).stream().map(this::toResponse).toList();
    }

    private TenantMaintenanceResponse toResponse(MaintenanceRequest m) {
        return new TenantMaintenanceResponse(
                m.getId(), m.getTitle(), m.getDescription(), m.getStatus(), m.getReportedAt(), m.getCost());
    }
}

package com.example.rental.controller;

import com.example.rental.dto.NotificationResponse;
import com.example.rental.notification.NotificationQueryService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenants/{tenantId}/notifications")
@PreAuthorize("hasAuthority('LANDLORD')")
public class NotificationController {

    private final NotificationQueryService queryService;

    public NotificationController(NotificationQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public List<NotificationResponse> list(@PathVariable Long tenantId) {
        return queryService.forTenant(tenantId);
    }

    @PostMapping("/{notificationId}/retry")
    public ResponseEntity<Void> retry(@PathVariable Long tenantId, @PathVariable Long notificationId) {
        queryService.retry(tenantId, notificationId);
        return ResponseEntity.noContent().build();
    }
}

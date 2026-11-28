package com.example.rental.controller;

import com.example.rental.dto.MaintenanceResponse;
import com.example.rental.dto.MaintenanceStatusRequest;
import com.example.rental.service.LandlordMaintenanceService;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
@PreAuthorize("hasAuthority('LANDLORD')")
public class LandlordMaintenanceController {

    private final LandlordMaintenanceService service;

    public LandlordMaintenanceController(LandlordMaintenanceService service) {
        this.service = service;
    }

    @GetMapping
    public List<MaintenanceResponse> getAll() {
        return service.getAllForLandlord();
    }

    @PatchMapping("/{maintenanceId}/status")
    public MaintenanceResponse updateStatus(
            @PathVariable Long maintenanceId,
            @Valid @RequestBody MaintenanceStatusRequest request) {
        return service.updateStatus(maintenanceId, request);
    }
}

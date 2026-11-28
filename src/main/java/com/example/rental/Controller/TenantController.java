package com.example.rental.controller;

import com.example.rental.dto.TenantRequest;
import com.example.rental.dto.TenantResponse;
import com.example.rental.service.TenantService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenants")
@PreAuthorize("hasAuthority('LANDLORD')")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }
    @PostMapping
    public TenantResponse create(
            @Valid @RequestBody TenantRequest request) {
        return tenantService.create(request);
    }

    @GetMapping
    public List<TenantResponse> getAll() {
        return tenantService.getAll();
    }

    @GetMapping("/{tenantId}")
    public TenantResponse getById(
            @PathVariable Long tenantId) {
        return tenantService.getById(tenantId);
    }

    @PutMapping("/{tenantId}")
    public TenantResponse update(
            @PathVariable Long tenantId,
            @Valid @RequestBody TenantRequest request) {
        return tenantService.update(tenantId, request);
    }
}
package com.example.rental.controller;

import com.example.rental.dto.LeaseRequest;
import com.example.rental.dto.LeaseResponse;
import com.example.rental.service.LeaseService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/leases")
@PreAuthorize("hasAuthority('LANDLORD')")
public class LeaseController {

    private final LeaseService leaseService;

    public LeaseController(LeaseService leaseService) {
        this.leaseService = leaseService;
    }

    @PostMapping
    public LeaseResponse create(
            @Valid @RequestBody LeaseRequest request) {
        return leaseService.create(request);
    }

    @GetMapping
    public List<LeaseResponse> getAll() {
        return leaseService.getAll();
    }

    @GetMapping("/{leaseId}")
    public LeaseResponse getById(
            @PathVariable Long leaseId) {
        return leaseService.getById(leaseId);
    }
}
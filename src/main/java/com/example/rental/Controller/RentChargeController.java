package com.example.rental.controller;

import com.example.rental.dto.*;
import com.example.rental.service.RentChargeGenerationService;
import com.example.rental.service.RentChargeService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rent-charges")
@PreAuthorize("hasAuthority('LANDLORD')")
public class RentChargeController {

    private final RentChargeService rentChargeService;
    private final RentChargeGenerationService generationService;

    public RentChargeController(
            RentChargeService rentChargeService,
            RentChargeGenerationService generationService) {
        this.rentChargeService = rentChargeService;
        this.generationService = generationService;
    }

    @PostMapping
    public RentChargeResponse create(
            @Valid @RequestBody RentChargeRequest request) {
        return rentChargeService.create(request);
    }

    // Creates any rent charges that are due on this landlord's leases.
    // Returns {"created": n}. Safe to call repeatedly.
    @PostMapping("/generate")
    public Map<String, Integer> generateDueCharges() {
        return Map.of("created",
                generationService.generateForCurrentLandlord());
    }

    @GetMapping("/lease/{leaseId}")
    public List<RentChargeResponse> getByLease(
            @PathVariable Long leaseId) {
        return rentChargeService.getByLease(leaseId);
    }

    @GetMapping("/{chargeId}")
    public RentChargeResponse getById(
            @PathVariable Long chargeId) {
        return rentChargeService.getById(chargeId);
    }
}

package com.example.rental.controller;

import com.example.rental.dto.MaintenanceLinkResponse;
import com.example.rental.service.MaintenanceAccessTokenService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class MaintenanceAccessTokenController {

    private final MaintenanceAccessTokenService tokenService;

    public MaintenanceAccessTokenController(
            MaintenanceAccessTokenService tokenService) {
        this.tokenService = tokenService;
    }

    // Public: the tenant's link is checked here before the form loads.
    @GetMapping("/public/maintenance/validate")
    public ResponseEntity<?> validateToken(@RequestParam String token) {
        try {
            tokenService.validateToken(token);
            return ResponseEntity.ok(
                    Map.of("message", "Maintenance link is valid"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Invalid or expired maintenance link"));
        }
    }

    // Landlord: issue a fresh tenant link for an active lease.
}

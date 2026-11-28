package com.example.rental.controller;

import com.example.rental.entity.MaintenanceRequest;
import com.example.rental.service.MaintenanceRequestService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/public/maintenance")
@Validated
public class MaintenanceRequestController {
    private final MaintenanceRequestService maintenanceRequestService;

    public MaintenanceRequestController(
            MaintenanceRequestService maintenanceRequestService) {
        this.maintenanceRequestService = maintenanceRequestService;
    }

    @PostMapping("/requests")
    public ResponseEntity<?> submitRequest(
            @RequestParam String token,
            @RequestParam @NotBlank @Size(max = 150) String title,
            @RequestParam @NotBlank String description) {
        try{
        MaintenanceRequest request =
                maintenanceRequestService.submitRequest(
                        token, title, description);
        
        return ResponseEntity.ok(Map.of(
                "message", "Maintenance request submitted successfully",
                "requestId", request.getId(),
                "status", request.getStatus().name()
        ));
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Invalid or expired maintenance link"));
        }
    }
}
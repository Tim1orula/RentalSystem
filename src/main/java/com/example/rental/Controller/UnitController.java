package com.example.rental.controller;

import com.example.rental.dto.*;
import com.example.rental.service.UnitService;

import jakarta.validation.Valid;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/units")
@PreAuthorize("hasAuthority('LANDLORD')")
public class UnitController {

    private final UnitService service;

    public UnitController(UnitService service) {
        this.service = service;
    }
    @PostMapping
    public ResponseEntity<UnitResponse> create(
            @Valid @RequestBody UnitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @GetMapping("/property/{propertyId}")
    public ResponseEntity<List<UnitResponse>> getByProperty(
            @PathVariable Long propertyId) {
        return ResponseEntity.ok(service.getByProperty(propertyId));
    }

    @GetMapping("/{unitId}")
    public ResponseEntity<UnitResponse> getById(
            @PathVariable Long unitId) {
        return ResponseEntity.ok(service.getById(unitId));
    }

    @PutMapping("/{unitId}")
    public ResponseEntity<UnitResponse> update(
            @PathVariable Long unitId,
            @Valid @RequestBody UnitRequest request) {
        return ResponseEntity.ok(service.update(unitId, request));
    }
}
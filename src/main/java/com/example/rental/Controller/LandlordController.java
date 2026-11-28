package com.example.rental.controller;

import com.example.rental.dto.*;
import com.example.rental.service.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/landlords")
public class LandlordController {

    private final LandlordService service;

    public LandlordController(LandlordService service) {
        this.service = service;
    }
    @PreAuthorize("hasAuthority('LANDLORD')")
    @PostMapping
    public ResponseEntity<LandlordDto> createLandlord(
            @RequestParam(required = true) String businessName) {
        LandlordDto dto=service.createLandlord(businessName);

        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }
}
package com.example.rental.controller;

import com.example.rental.dto.*;
import com.example.rental.service.*;

import java.util.*;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/property")
public class PropertyController {

    private final PropertyService service;
    public PropertyController(PropertyService service) {
        this.service = service;
    }
    @PreAuthorize("hasAuthority('LANDLORD')")
    @PostMapping("/create")
    public ResponseEntity<PropertyResponse> createProperty( @Valid @RequestBody PropertyDto dto) {
      PropertyResponse d=service.addProperty(dto);
    return ResponseEntity.status(HttpStatus.CREATED).body(d);
    }
    @PreAuthorize("hasAuthority('LANDLORD')")
    @GetMapping()
    public ResponseEntity<ArrayList<PropertyResponse>> getAll() {
      ArrayList<PropertyResponse> d=service.getAll();
      return ResponseEntity.ok(d);
    }
    @PreAuthorize("hasAuthority('LANDLORD')")
    @GetMapping("/{propertyId}")
    public ResponseEntity<PropertyResponse> getProperty(@PathVariable Long propertyId) {
      PropertyResponse d=service.getById(propertyId);
      return ResponseEntity.ok(d);
    }
    @PreAuthorize("hasAuthority('LANDLORD')")
    @PutMapping("/{propertyId}")
    public ResponseEntity<PropertyResponse> updateProperty(@PathVariable Long propertyId,@RequestParam String name) {
      PropertyResponse d=service.update(propertyId,name);
      return ResponseEntity.status(200).body(d);
    }
    
}
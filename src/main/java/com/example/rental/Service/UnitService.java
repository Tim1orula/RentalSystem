package com.example.rental.service;

import com.example.rental.dto.*;
import com.example.rental.entity.*;
import com.example.rental.repository.*;
import com.example.rental.exception.*;

import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UnitService {

    private final UnitRepository unitRepo;
    private final PropertyRepository propertyRepo;

    public UnitService(
            UnitRepository unitRepo,
            PropertyRepository propertyRepo) {
        this.unitRepo = unitRepo;
        this.propertyRepo = propertyRepo;
    }

    private String currentUsername() {
        return SecurityContextHolder.getContext()
                .getAuthentication().getName();
    }

    private Property ownedProperty(Long propertyId) {
        Property property = propertyRepo.findById(propertyId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Property not found"));

        if (!property.getLandlord().getUser()
                .getUsername().equals(currentUsername())) {
            throw new org.springframework.security.access.AccessDeniedException(
                "You do not own this property");
        }

        return property;
    }

    private UnitResponse toResponse(Unit unit) {
        return new UnitResponse(
            unit.getId(),
            unit.getProperty().getId(),
            unit.getUnitNumber(),
            unit.getUnitType(),
            unit.getDefaultRentAmount(),
            unit.getStatus(),
            unit.getDescription()
        );
    }

    @Transactional
    public UnitResponse create(UnitRequest request) {
        Property property = ownedProperty(request.propertyId());

        if (unitRepo.existsByPropertyIdAndUnitNumber(
                property.getId(), request.unitNumber())) {
            throw new ConflictException(
                "This unit number already exists in the property");
        }

        Unit unit = new Unit();
        unit.setProperty(property);
        unit.setUnitNumber(request.unitNumber());
        unit.setUnitType(request.unitType());
        unit.setDefaultRentAmount(request.defaultRentAmount());
        unit.setDescription(request.description());

        return toResponse(unitRepo.save(unit));
    }

    @Transactional(readOnly = true)
    public List<UnitResponse> getByProperty(Long propertyId) {
        ownedProperty(propertyId);

        return unitRepo.findByPropertyId(propertyId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UnitResponse getById(Long unitId) {
        Unit unit = unitRepo.findById(unitId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Unit not found"));

        ownedProperty(unit.getProperty().getId());

        return toResponse(unit);
    }

    @Transactional
    public UnitResponse update(Long unitId, UnitRequest request) {
        Unit unit = unitRepo.findById(unitId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Unit not found"));

        ownedProperty(unit.getProperty().getId());

        if (!unit.getProperty().getId().equals(request.propertyId())) {
            throw new ConflictException(
                "A unit cannot be moved to another property");
        }

        if (!unit.getUnitNumber().equals(request.unitNumber())
                && unitRepo.existsByPropertyIdAndUnitNumber(
                    unit.getProperty().getId(), request.unitNumber())) {
            throw new ConflictException(
                "This unit number already exists in the property");
        }

        unit.setUnitNumber(request.unitNumber());
        unit.setUnitType(request.unitType());
        unit.setDefaultRentAmount(request.defaultRentAmount());
        unit.setDescription(request.description());

        return toResponse(unitRepo.save(unit));
    }
}
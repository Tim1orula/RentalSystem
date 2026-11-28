package com.example.rental.service;

import com.example.rental.entity.*;
import com.example.rental.repository.*;
import com.example.rental.exception.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Service
public class MaintenanceRequestService {

    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final MaintenanceAccessTokenService tokenService;

    public MaintenanceRequestService(
            MaintenanceRequestRepository maintenanceRequestRepository,
            MaintenanceAccessTokenService tokenService) {
        this.maintenanceRequestRepository = maintenanceRequestRepository;
        this.tokenService = tokenService;
    }

    @Transactional
    public MaintenanceRequest submitRequest(
            String token,
            String title,
            String description) {

        Lease lease = tokenService.validateToken(token);
        boolean duplicate =
        maintenanceRequestRepository.existsByUnitIdAndTenantIdAndTitleIgnoreCaseAndReportedAtAfter(lease.getUnit().getId(),lease.getTenant().getId(),title.trim(),LocalDateTime.now().minusHours(24) );
        if (duplicate) {
          //throw new ResponseStatusException(
            //HttpStatus.CONFLICT,
          throw new ConflictException(
            "A similar maintenance request was submitted within the last 24 hours");
        }
        MaintenanceRequest request = new MaintenanceRequest();
        request.setUnit(lease.getUnit());
        request.setTenant(lease.getTenant());
        request.setTitle(title.trim());
        request.setDescription(description);
        request.setStatus(MaintenanceStatus.OPEN);

        return maintenanceRequestRepository.save(request);
    }
}
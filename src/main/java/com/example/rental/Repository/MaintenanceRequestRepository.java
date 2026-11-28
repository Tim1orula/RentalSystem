package com.example.rental.repository;

import java.util.Optional;

import java.util.List;

import com.example.rental.entity.MaintenanceRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface MaintenanceRequestRepository
        extends JpaRepository<MaintenanceRequest, Long> {

    boolean existsByUnitIdAndTenantIdAndTitleIgnoreCaseAndReportedAtAfter(
            Long unitId,
            Long tenantId,
            String title,
            LocalDateTime reportedAfter
    );
        
    List<MaintenanceRequest> findByUnitPropertyLandlordIdOrderByReportedAtDesc(
            Long landlordId);

    List<MaintenanceRequest> findByTenantIdOrderByReportedAtDesc(Long tenantId);

    Optional<MaintenanceRequest> findByIdAndUnitPropertyLandlordId(
            Long id, Long landlordId);

}

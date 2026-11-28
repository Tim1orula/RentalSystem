package com.example.rental.repository;

import com.example.rental.entity.RentCharge;
import com.example.rental.entity.ChargeStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RentChargeRepository
        extends JpaRepository<RentCharge, Long> {

    List<RentCharge> findByLeaseIdOrderByDueDateAsc(Long leaseId);

    boolean existsByLeaseIdAndPeriodStartAndPeriodEnd(
        Long leaseId,
        java.time.LocalDate periodStart,
        java.time.LocalDate periodEnd
    );

    List<RentCharge> findByLeaseTenantIdOrderByDueDateAsc(Long tenantId);
        
    // True when any existing charge overlaps the period [periodStart, periodEnd].
    boolean existsByLeaseIdAndPeriodStartLessThanEqualAndPeriodEndGreaterThanEqual(
        Long leaseId,
        java.time.LocalDate periodEnd,
        java.time.LocalDate periodStart
    );


    java.util.List<RentCharge> findByStatusInAndDueDateBefore(
            java.util.Collection<ChargeStatus> statuses, java.time.LocalDate date);
}

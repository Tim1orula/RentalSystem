package com.example.rental.repository;

import com.example.rental.entity.TenantCredit;
import com.example.rental.entity.CreditStatus;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TenantCreditRepository
        extends JpaRepository<TenantCredit, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c FROM TenantCredit c
        WHERE c.tenant.id = :tenantId
          AND c.status IN :statuses
          AND c.remainingAmount > 0
        ORDER BY c.createdAt ASC, c.id ASC
        """)
    List<TenantCredit> findAvailableCreditsForUpdate(
        @Param("tenantId") Long tenantId,
        @Param("statuses") List<CreditStatus> statuses
    );
        }
package com.example.rental.repository;

import com.example.rental.entity.CreditAllocation;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface CreditAllocationRepository
        extends JpaRepository<CreditAllocation, Long> {

    @Query("""
        SELECT COALESCE(SUM(ca.amountApplied), 0)
        FROM CreditAllocation ca
        WHERE ca.charge.id = :chargeId
        """)
    BigDecimal sumCreditAppliedToCharge(
        @Param("chargeId") Long chargeId
    );
        }
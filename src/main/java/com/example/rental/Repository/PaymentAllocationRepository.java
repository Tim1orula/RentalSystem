package com.example.rental.repository;

import com.example.rental.entity.PaymentAllocation;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentAllocationRepository
        extends JpaRepository<PaymentAllocation, Long> {

    List<PaymentAllocation> findByPaymentId(Long paymentId);

    @Query("""
        SELECT COALESCE(SUM(pa.amountAllocated), 0)
        FROM PaymentAllocation pa
        WHERE pa.charge.id = :chargeId
        """)
    BigDecimal sumAllocatedToCharge(
        @Param("chargeId") Long chargeId
    );
        }
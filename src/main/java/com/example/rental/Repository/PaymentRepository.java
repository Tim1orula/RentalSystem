package com.example.rental.repository;

import com.example.rental.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByReference(String reference);
    
    List<Payment> findByTenantIdAndLandlordIdOrderByPaymentDateDesc(
    Long tenantId, Long landlordId);

    Optional<Payment> findByIdAndLandlordId(
    Long paymentId, Long landlordId);

    List<Payment> findByLeaseUnitPropertyIdAndLandlordIdOrderByPaymentDateDesc(
        Long propertyId, Long landlordId);

    // Tenant portal: every payment made by this tenant.
    List<Payment> findByTenantIdOrderByPaymentDateDesc(Long tenantId);
}
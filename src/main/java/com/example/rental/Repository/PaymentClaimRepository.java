package com.example.rental.repository;

import com.example.rental.entity.ClaimStatus;
import com.example.rental.entity.PaymentClaim;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentClaimRepository extends JpaRepository<PaymentClaim, Long> {

    boolean existsByReference(String reference);

    List<PaymentClaim> findByTenantIdOrderByCreatedAtDesc(Long tenantId);

    List<PaymentClaim> findByLeaseUnitPropertyLandlordIdAndStatusOrderByCreatedAtAsc(
            Long landlordId, ClaimStatus status);

    Optional<PaymentClaim> findByIdAndLeaseUnitPropertyLandlordId(Long id, Long landlordId);
}

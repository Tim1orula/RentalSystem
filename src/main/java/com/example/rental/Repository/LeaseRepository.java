
package com.example.rental.repository;

import java.util.Optional;

import com.example.rental.entity.Lease;
import com.example.rental.entity.LeaseStatus;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface LeaseRepository extends JpaRepository<Lease, Long> {

    boolean existsByUnitIdAndStatus(
        Long unitId,
        LeaseStatus status
    );

    List<Lease> findByUnitPropertyLandlordId(Long landlordId);

    List<Lease> findByTenantIdAndStatusOrderByStartDateAsc(
        Long tenantId,
        LeaseStatus status
    );
    boolean existsByTenantIdAndUnitPropertyLandlordId(
    Long tenantId, Long landlordId);

    Optional<Lease> findByIdAndUnitPropertyLandlordId(Long id, Long landlordId);


    List<Lease> findByStatus(LeaseStatus status);

    /** Locks a lease for its landlord; used to serialize token re-issuing. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    @Query("SELECT l FROM Lease l WHERE l.id = :leaseId AND l.unit.property.landlord.id = :landlordId")
    Optional<Lease> findByIdForUpdateAndLandlord(
        @Param("leaseId") Long leaseId,
        @Param("landlordId") Long landlordId);

}

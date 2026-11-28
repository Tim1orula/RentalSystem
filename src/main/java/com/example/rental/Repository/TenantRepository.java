package com.example.rental.repository;

import com.example.rental.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.QueryHints;

import java.util.List;
import java.util.Optional;

public interface TenantRepository extends JpaRepository<Tenant, Long> {

    Optional<Tenant> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
    @Query("""
        SELECT DISTINCT t
        FROM Tenant t
        JOIN t.leases l
        WHERE l.unit.property.landlord.id = :landlordId
          AND l.status = com.example.rental.entity.LeaseStatus.ACTIVE
        ORDER BY t.createdAt DESC
        """)
    List<Tenant> findTenantsForLandlord(
        @Param("landlordId") Long landlordId
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
@Query("""
    SELECT t FROM Tenant t
    WHERE t.id = :tenantId
    """)
     Optional<Tenant> findByIdForUpdate(
    @Param("tenantId") Long tenantId);
}
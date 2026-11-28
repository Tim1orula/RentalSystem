package com.example.rental.repository;

import com.example.rental.entity.Unit;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UnitRepository extends JpaRepository<Unit, Long> {

    boolean existsByPropertyIdAndUnitNumber(
        Long propertyId, String unitNumber
    );

    List<Unit> findByPropertyId(Long propertyId);

    /** Serializes lease creation for the same unit so two requests cannot both succeed. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "5000"))
    @Query("SELECT u FROM Unit u WHERE u.id = :unitId")
    Optional<Unit> findByIdForUpdate(@Param("unitId") Long unitId);
}

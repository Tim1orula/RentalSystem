package com.example.rental.repository;

import com.example.rental.entity.MaintenanceAccessToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaintenanceAccessTokenRepository
        extends JpaRepository<MaintenanceAccessToken, Long> {

    Optional<MaintenanceAccessToken> findByTokenHash(String tokenHash);

    List<MaintenanceAccessToken> findByLeaseIdAndRevokedFalse(Long leaseId);
}

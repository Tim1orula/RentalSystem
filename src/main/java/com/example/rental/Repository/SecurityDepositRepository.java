package com.example.rental.repository;

import com.example.rental.entity.SecurityDeposit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SecurityDepositRepository
        extends JpaRepository<SecurityDeposit, Long> {

    Optional<SecurityDeposit> findByLeaseId(Long leaseId);

    boolean existsByLeaseId(Long leaseId);
        }
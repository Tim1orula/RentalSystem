package com.example.rental.repository;
import com.example.rental.entity.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LandlordRepository extends JpaRepository<Landlord,Long>{
 public boolean existsByUserId(Long id);
 Optional<Landlord> findByUserUsername(String username);
}
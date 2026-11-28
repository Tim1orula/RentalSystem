package com.example.rental.repository;
import com.example.rental.entity.*;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;



@Repository
public interface PropertyRepository extends JpaRepository<Property,Long>{
 boolean existsByLandlordIdAndNameAndAddress(Long id,String name,String address);
}
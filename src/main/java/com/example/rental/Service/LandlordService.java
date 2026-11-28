package com.example.rental.service;

import com.example.rental.entity.*;
import com.example.rental.repository.*;
import com.example.rental.exception.*;
import com.example.rental.dto.*;

import java.time.LocalDateTime;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LandlordService {
    private final LandlordRepository landlordRepo;
    private final UserRepository userRepo;

    public LandlordService(LandlordRepository l,UserRepository u) {
        landlordRepo= l;
        userRepo= u;
    }

    @Transactional
    public LandlordDto createLandlord(String businessName) {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepo.findByUsername(username).orElseThrow(() ->
        new ResourceNotFoundException("User not found"));
        
        if (landlordRepo.existsByUserId(user.getId())) {
            throw new ConflictException("Landlord profile already exists");
        }

        Landlord landlord = new Landlord();
        landlord.setBusinessName(businessName);
        landlord.setCreatedAt(LocalDateTime.now());
        landlord.setUser(user);

        return display(landlordRepo.save(landlord));
    }
    public LandlordDto display(Landlord l){
      return new LandlordDto(l.getId(),l.getUser().getId(),l.getUser().getFirstName()+" "+l.getUser().getLastName(),l.getBusinessName());
    }
}
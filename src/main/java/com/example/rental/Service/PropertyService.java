package com.example.rental.service;

import com.example.rental.entity.*;
import com.example.rental.repository.*;
import com.example.rental.exception.*;
import com.example.rental.dto.*;

import java.time.LocalDateTime;
import java.util.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepo;
    private final LandlordRepository landlordRepo;

    public PropertyService(PropertyRepository p,LandlordRepository l) {
        landlordRepo= l;
        propertyRepo= p;
    }

    @Transactional
    public PropertyResponse addProperty(PropertyDto dto) {
        Landlord landlord=getAuth();
        if(propertyRepo.existsByLandlordIdAndNameAndAddress(landlord.getId(),dto.propertyName(),dto.address())){
          throw new ConflictException("Property already exists.");
        }
        Property property= new Property();
        property.setDescription(dto.description());
        property.setCreatedAt(LocalDateTime.now());
        property.setUpdatedAt(LocalDateTime.now());
        property.setLandlord(landlord);
        property.setName(dto.propertyName());
        property.setAddress(dto.address());
   
        return display(propertyRepo.save(property));
    }
    @Transactional(readOnly=true)
    public ArrayList<PropertyResponse> getAll(){
      List<Property> properties=getAuth().getProperties();
      ArrayList<PropertyResponse> dto=new ArrayList<>();
      for (Property p:properties){
        dto.add(display(p));
      }
      return dto;
    }
    @Transactional(readOnly=true)
    public PropertyResponse getById(Long id){
      List<Property> properties=getAuth().getProperties();
      for (Property p:properties){
        if(p.getId() != null && p.getId().equals(id)){
          return display(p);
        }
      }
      throw new ResourceNotFoundException("Property with ID "+id+" not found.");
    }
    @Transactional
    public PropertyResponse update(Long id,String name){
      List<Property> properties=getAuth().getProperties();
      for(Property p:properties){
        if(p.getId()==id){
          p.setName(name);
          return display(propertyRepo.save(p));
        }
      }
      throw new ResourceNotFoundException("Property with ID "+id+" not found.");
    }
    public Landlord getAuth(){
      Authentication auth=SecurityContextHolder.getContext().getAuthentication();
      String username=auth.getName();
      Landlord landlord=landlordRepo.findByUserUsername(username).orElseThrow(()-> new ResourceNotFoundException("Landlord not found."));
      return landlord;
    }
    public PropertyResponse display(Property p){
      return new PropertyResponse(p.getId(),p.getLandlord().getUser().getFirstName()+" "+p.getLandlord().getUser().getLastName(),p.getName(),p.getAddress(),p.getDescription(),p.getImagePath()!=null);
    }
}
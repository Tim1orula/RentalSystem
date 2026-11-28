package com.example.rental.dto;
import jakarta.validation.constraints.NotBlank;

public record PropertyDto(@NotBlank(message="Property Name is required")String propertyName,@NotBlank(message="Address is required")String address,String description){
}
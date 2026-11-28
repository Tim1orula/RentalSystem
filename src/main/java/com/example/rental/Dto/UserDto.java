package com.example.rental.dto;
import com.example.rental.entity.*;
import com.fasterxml.jackson.annotation.JsonProperty;

public record UserDto(@JsonProperty("User Id")Long id,@JsonProperty("Name")String name,@JsonProperty("Username")String username,@JsonProperty("Email")String email,@JsonProperty("Phone number")String phone,@JsonProperty("User Position")UserRole role){}

package com.example.rental.dto; 
import com.example.rental.entity.*; 
import jakarta.validation.constraints.*; 

public record RegisterDto(@NotBlank(message="First name can not be blank") String firstName,@NotBlank(message="Last name can not be blank") String lastName,@NotBlank(message="Username can not be blank") String username,@NotBlank(message="Email can not be blank") @Email(message="Invalid email format.") String email,@NotBlank(message="Password can not be blank") @Size(min=8) String password,@NotBlank(message="Phone number is required") String phone){}

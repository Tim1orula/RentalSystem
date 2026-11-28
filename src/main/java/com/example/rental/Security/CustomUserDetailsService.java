package com.example.rental.security;
import com.example.rental.exception.*;
import com.example.rental.repository.*;
import com.example.rental.entity.*;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService{
  private UserRepository repository;

  public CustomUserDetailsService(UserRepository u){repository=u;}
  @Override
  public CustomUserDetails loadUserByUsername(String username) throws ResourceNotFoundException{
    User user=repository.findByUsername(username).orElseThrow(()->new UsernameNotFoundException("Invalid username or password."));
    return new CustomUserDetails(user);
  }
}
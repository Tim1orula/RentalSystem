package com.example.rental.security;
import com.example.rental.entity.*;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.Collection;
import java.util.Collections;


public class CustomUserDetails implements UserDetails{
  private User user;
  public CustomUserDetails(User user){
    this.user=user;
  }
  @Override 
  public String getUsername(){
    return user.getUsername();
  }
  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    if (user.getRole() != null) {
      return Collections.singletonList(new SimpleGrantedAuthority(user.getRole().name()));
      }
      return Collections.emptyList();
    }
  @Override  
  public String getPassword(){
    return user.getPassword();
  }
  @Override
  public boolean isEnabled(){
    return true;
  }
  @Override
  public boolean isCredentialsNonExpired(){
    return true;
  }
  @Override
  public boolean isAccountNonExpired(){
    return true;
  }
  @Override
  public boolean isAccountNonLocked(){
    return true;
  }
}
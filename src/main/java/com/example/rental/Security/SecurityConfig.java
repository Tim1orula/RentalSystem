package com.example.rental.security;

import com.example.rental.jwt.JwtFilter;

import org.springframework.context.annotation.*;
import org.springframework.security.authentication.*; 
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration; 
import org.springframework.security.config.annotation.web.builders.HttpSecurity; import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; 
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@Configuration 
@EnableMethodSecurity
public class SecurityConfig{
  final CustomUserDetailsService uds; 
  final JwtFilter jwtFilter;
  public SecurityConfig(CustomUserDetailsService u,JwtFilter j){uds=u;jwtFilter=j;} 
  
  @Bean
  BCryptPasswordEncoder passwordEncoder(){
    return new BCryptPasswordEncoder();
  } 
  @Bean 
  DaoAuthenticationProvider authenticationProvider(BCryptPasswordEncoder e){
    DaoAuthenticationProvider provider=new DaoAuthenticationProvider(uds);
    provider.setPasswordEncoder(e);
    return provider;
  }
  @Bean 
  AuthenticationManager authenticationManager(AuthenticationConfiguration c)throws Exception{
    return c.getAuthenticationManager();
  } 
  
  @Bean 
  SecurityFilterChain filterChain(HttpSecurity h)throws Exception{
    h.csrf(c->c.disable())
      .authorizeHttpRequests(a->a.requestMatchers("/auth/**","/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**","/public/maintenance/**","/actuator/health","/actuator/health/**","/index.html","/css/**","/js/**","/assets/**","/","/actuator/**").permitAll()
      .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/property/*/image").hasAnyAuthority("LANDLORD", "TENANT")
      .requestMatchers("/api/tenant/**").hasAuthority("TENANT")
      .anyRequest().hasAnyAuthority("LANDLORD", "ADMIN"))
      .addFilterBefore(jwtFilter,UsernamePasswordAuthenticationFilter.class)
      .headers(x->x.frameOptions(f->f.disable()))
      .logout(l->l.logoutUrl("/auth/logout")
      .logoutSuccessHandler((q,r,au)->r.setStatus(204)));
    return h.build();
  }
}

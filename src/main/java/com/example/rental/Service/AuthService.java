
package com.example.rental.service;

import com.example.rental.repository.*;
import com.example.rental.entity.*;
import com.example.rental.jwt.JwtService;
import com.example.rental.dto.*;
import com.example.rental.exception.*;
import com.example.rental.security.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final LoginRateLimiter rateLimiter;

    public AuthService(
            UserRepository repo,
            PasswordEncoder encoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            LoginRateLimiter rateLimiter
    ) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.rateLimiter = rateLimiter;
    }

    public UserDto register(RegisterDto dto) {
        if (repo.existsByEmail(dto.email()))
            throw new ConflictException("User already exist.");

        if (repo.existsByUsername(dto.username()))
            throw new ConflictException("Username already taken.");

        User user = new User();
        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setPhone(dto.phone());
        user.setEmail(dto.email().toLowerCase());
        user.setUsername(dto.username());
        user.setRole(UserRole.LANDLORD);
        user.setCreatedAt(LocalDateTime.now());
        user.setPassword(encoder.encode(dto.password()));

        return toDto(repo.save(user));
    }

    public String login(LoginDto dto) {

        String username = dto.username();

        if (rateLimiter.isAccountBlocked(username)) {
            throw new TooManyLoginAttemptsException("Too many failed login attempts. Try again later."
            );
        }
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username,dto.password()));
        } catch (AuthenticationException ex) {rateLimiter.recordAccountFailure(username);throw ex;
        }
        rateLimiter.resetAccountFailures(username);
        UserDetails userDetails =userDetailsService.loadUserByUsername(username);
      return jwtService.generateToken(userDetails);
    }

    static UserDto toDto(User u) {
        return new UserDto(
                u.getId(),
                u.getFirstName() + " " + u.getLastName(),
                u.getUsername(),
                u.getEmail(),
                u.getPhone(),
                u.getRole()
        );
    }
}

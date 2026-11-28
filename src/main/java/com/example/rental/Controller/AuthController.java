
package com.example.rental.controller;

import com.example.rental.dto.*;
import com.example.rental.service.AuthService;
import com.example.rental.security.LoginRateLimiter;
import com.example.rental.exception.TooManyLoginAttemptsException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService service;
    private final LoginRateLimiter rateLimiter;

    public AuthController(
            AuthService service,
            LoginRateLimiter rateLimiter
    ) {
        this.service = service;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/register")
    ResponseEntity<UserDto> register(
            @Valid @RequestBody RegisterDto d
    ) {
        return ResponseEntity.status(201).body(service.register(d));
    }

    @PostMapping("/login")
    ResponseEntity<String> login(
            @Valid @RequestBody LoginDto d,
            HttpServletRequest request
    ) {

        String ipAddress = request.getRemoteAddr();

        // Check IP request limit
        if (!rateLimiter.allowIp(ipAddress)) {
            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many login requests from this IP. Try again later.");
        }

        try {
            String token = service.login(d);
            return ResponseEntity.ok(token);

        } catch (TooManyLoginAttemptsException ex) {
            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(ex.getMessage());
        }
    }
}

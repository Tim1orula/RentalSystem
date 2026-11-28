package com.example.rental.controller;

import com.example.rental.dto.TenantAccountResponse;
import com.example.rental.dto.TenantLoginDto;
import com.example.rental.dto.TenantRegisterDto;
import com.example.rental.exception.TooManyLoginAttemptsException;
import com.example.rental.security.LoginRateLimiter;
import com.example.rental.tenant.TenantAccountService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth/tenant")
public class TenantAuthController {

    private final TenantAccountService accounts;
    private final LoginRateLimiter rateLimiter;

    public TenantAuthController(TenantAccountService accounts, LoginRateLimiter rateLimiter) {
        this.accounts = accounts;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/register")
    ResponseEntity<TenantAccountResponse> register(@Valid @RequestBody TenantRegisterDto dto) {
        return ResponseEntity.status(201).body(accounts.register(dto));
    }

    @PostMapping("/login")
    ResponseEntity<String> login(@Valid @RequestBody TenantLoginDto dto, HttpServletRequest request) {
        if (!rateLimiter.allowIp(request.getRemoteAddr())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many login requests from this IP. Try again later.");
        }
        try {
            return ResponseEntity.ok(accounts.login(dto));
        } catch (TooManyLoginAttemptsException ex) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(ex.getMessage());
        }
    }
}

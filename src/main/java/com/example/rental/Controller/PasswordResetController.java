package com.example.rental.controller;

import com.example.rental.dto.ForgotPasswordRequest;
import com.example.rental.dto.ResetPasswordRequest;
import com.example.rental.service.PasswordResetService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth/password")
public class PasswordResetController {

    private final PasswordResetService resets;

    public PasswordResetController(PasswordResetService resets) {
        this.resets = resets;
    }

    @PostMapping("/forgot")
    public ResponseEntity<Map<String, String>> forgot(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpRequest) {
        if (!resets.allowResetRequest(request.accountType(), request.identifier(), httpRequest.getRemoteAddr())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("message", "Too many reset requests for these details. Please wait a few minutes and try again."));
        }
        resets.requestReset(request.accountType(), request.identifier());
        return ResponseEntity.ok(Map.of(
                "message", "If an account matches those details, we've sent a reset link to its email address."));
    }

    @PostMapping("/reset")
    public ResponseEntity<Map<String, String>> reset(@Valid @RequestBody ResetPasswordRequest request) {
        resets.reset(request.token(), request.password());
        return ResponseEntity.ok(Map.of("message", "Your password has been changed. You can sign in now."));
    }
}

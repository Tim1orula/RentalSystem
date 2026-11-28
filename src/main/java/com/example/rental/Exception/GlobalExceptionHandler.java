package com.example.rental.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.FieldError;

import java.time.LocalDateTime;
import java.util.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<?> handleUnfoundResource(ResourceNotFoundException e) {
        return r(404, e.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    ResponseEntity<?> handleConflicts(ConflictException e) {
        return r(409, e.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    ResponseEntity<?> handleForbiddenException(ForbiddenException e) {
        return r(403, e.getMessage());
    }

    @ExceptionHandler(UserNotFoundException.class)
    ResponseEntity<?> handleUserNotFoundException(UserNotFoundException e) {
        return r(404, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> handleInvalidArguments(MethodArgumentNotValidException e) {
        List<FieldError> errors = e.getBindingResult().getFieldErrors();
        ArrayList<String> error = new ArrayList<>();
        for (FieldError fieldError : errors) {
            error.add(fieldError.getField() + ":" + fieldError.getDefaultMessage());
        }
        return v(400, error);
    }

    // Malformed JSON and wrong-typed path/query values are client errors.
    // Spring would answer 400 for these; keep that instead of a 500.
    @ExceptionHandler({
        org.springframework.http.converter.HttpMessageNotReadableException.class,
        org.springframework.beans.TypeMismatchException.class
    })
    ResponseEntity<?> handleMalformedRequest(Exception e) {
        return r(400, "Malformed request");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<?> handleBadArgument(IllegalArgumentException e) {
        return r(400, e.getMessage());
    }

    // Unique constraints (e.g. a duplicate payment reference or tenant email)
    // can still fail after a pre-check passed under concurrent requests.
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<?> handleDataIntegrity(DataIntegrityViolationException e) {
        log.info("Data integrity conflict: {}", e.getMostSpecificCause().getClass().getSimpleName());
        return r(409, "This change conflicts with existing data. Check for duplicates and try again.");
    }

    // A lock wait that timed out means another request is working on the same
    // record. Asking the client to retry is safer than making them wait.
    @ExceptionHandler(ConcurrencyFailureException.class)
    ResponseEntity<?> handleConcurrency(ConcurrencyFailureException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .header(HttpHeaders.RETRY_AFTER, "2")
                .body(new ApiError(LocalDateTime.now(), 409,
                        "Another update is in progress on this record. Please retry."));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<?> handleAccessDenied(AccessDeniedException e) {
        return r(403, e.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<?> handleAuthentication(AuthenticationException e) {
        return r(401, "Authentication failed");
    }

    // Keep Spring's own status codes (400 for bad JSON, 404 for unknown routes,
    // 405, and so on) instead of turning them into 500s.
    @ExceptionHandler(Exception.class)
    ResponseEntity<?> handleUnexpected(Exception e) {
        if (e instanceof ErrorResponse errorResponse) {
            return r(errorResponse.getStatusCode().value(), e.getMessage());
        }
        log.error("Unhandled error", e);
        return r(500, "An unexpected error occurred. Please try again later.");
    }

    ResponseEntity<?> r(int s, String m) {
        return ResponseEntity.status(s).body(new ApiError(LocalDateTime.now(), s, m));
    }

    ResponseEntity<?> v(int s, ArrayList<String> m) {
        return ResponseEntity.status(s).body(new ValidationResponse(LocalDateTime.now(), s, m));
    }

    record ApiError(LocalDateTime timestamp, int status, String message) {}

    record ValidationResponse(LocalDateTime timestamp, int status, ArrayList<String> message) {}
}

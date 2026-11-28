package com.example.rental.tenant;

import com.example.rental.dto.TenantAccountResponse;
import com.example.rental.dto.TenantLoginDto;
import com.example.rental.dto.TenantRegisterDto;
import com.example.rental.entity.Tenant;
import com.example.rental.exception.ConflictException;
import com.example.rental.exception.ResourceNotFoundException;
import com.example.rental.exception.TooManyLoginAttemptsException;
import com.example.rental.jwt.JwtService;
import com.example.rental.repository.TenantRepository;
import com.example.rental.security.LoginRateLimiter;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@Service
public class TenantAccountService {

    private static final String NO_MATCH =
            "No tenant record matches these details. Ask your landlord to check your details.";

    private final TenantRepository tenants;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final LoginRateLimiter rateLimiter;

    public TenantAccountService(
            TenantRepository tenants,
            PasswordEncoder encoder,
            JwtService jwtService,
            LoginRateLimiter rateLimiter
    ) {
        this.tenants = tenants;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.rateLimiter = rateLimiter;
    }

    /**
     * Activates a tenant account. Succeeds only when a tenant the landlord has
     * already added matches the phone or email AND the national ID.
     */
    @Transactional
    public TenantAccountResponse register(TenantRegisterDto dto) {
        Tenant tenant = findByEmailOrPhone(dto.email(), dto.phone())
                .filter(t -> sameNationalId(t.getNationalId(), dto.nationalId()))
                .orElseThrow(() -> new ResourceNotFoundException(NO_MATCH));

        if (tenant.getPasswordHash() != null) {
            throw new ConflictException("An account already exists for this tenant. Sign in instead.");
        }

        tenant.setPasswordHash(encoder.encode(dto.password()));
        tenant.setAccountActivatedAt(LocalDateTime.now());
        tenants.save(tenant);

        return new TenantAccountResponse(tenant.getId(), tenant.getFirstName() + " " + tenant.getLastName());
    }

    /** Signs in with a phone number or an email address, and returns a tenant token. */
    @Transactional(readOnly = true)
    public String login(TenantLoginDto dto) {
        String identifier = dto.identifier().trim();

        if (rateLimiter.isAccountBlocked(identifier)) {
            throw new TooManyLoginAttemptsException("Too many failed login attempts. Try again later.");
        }

        Optional<Tenant> found = identifier.contains("@")
                ? tenants.findByEmailIgnoreCase(identifier)
                : findByPhone(identifier);

        // The same message for unknown accounts, accounts without a password and wrong passwords.
        Tenant tenant = found
                .filter(t -> t.getPasswordHash() != null)
                .filter(t -> encoder.matches(dto.password(), t.getPasswordHash()))
                .orElse(null);

        if (tenant == null) {
            rateLimiter.recordAccountFailure(identifier);
            throw new BadCredentialsException("Incorrect phone/email or password.");
        }

        rateLimiter.resetAccountFailures(identifier);
        return jwtService.generateTenantToken(tenant.getId());
    }

    /** Finds a tenant by email address (if it contains @) or by phone number. */
    public Optional<Tenant> findByIdentifier(String identifier) {
        String id = identifier.trim();
        return id.contains("@") ? tenants.findByEmailIgnoreCase(id) : findByPhone(id);
    }

    private Optional<Tenant> findByEmailOrPhone(String email, String phone) {
        if (email != null && !email.isBlank()) {
            Optional<Tenant> byEmail = tenants.findByEmailIgnoreCase(email.trim());
            if (byEmail.isPresent()) {
                return byEmail;
            }
        }
        if (phone != null && !phone.isBlank()) {
            return findByPhone(phone);
        }
        return Optional.empty();
    }

    // Phone numbers are stored as typed, so compare normalized forms.
    // A full scan is fine at this scale. Add a normalized column if the tenant count grows.
    private Optional<Tenant> findByPhone(String phone) {
        String wanted = PhoneNormalizer.normalize(phone);
        if (wanted == null) {
            return Optional.empty();
        }
        return tenants.findAll().stream()
                .filter(t -> Objects.equals(PhoneNormalizer.normalize(t.getPhone()), wanted))
                .findFirst();
    }

    private static boolean sameNationalId(String stored, String given) {
        return stored != null && given != null && stored.trim().equalsIgnoreCase(given.trim());
    }
}

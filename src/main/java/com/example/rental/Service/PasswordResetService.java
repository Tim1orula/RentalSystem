package com.example.rental.service;

import com.example.rental.entity.*;
import com.example.rental.exception.ResourceNotFoundException;
import com.example.rental.notification.NotificationService;
import com.example.rental.notification.NotificationTemplates;
import com.example.rental.repository.PasswordResetTokenRepository;
import com.example.rental.repository.TenantRepository;
import com.example.rental.repository.UserRepository;
import com.example.rental.tenant.TenantAccountService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Base64;
import java.util.Deque;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PasswordResetService {

    static final String TENANT = "TENANT";
    static final String LANDLORD = "LANDLORD";
    private static final Duration VALIDITY = Duration.ofMinutes(30);
    private static final Duration RESET_WINDOW = Duration.ofMinutes(5);
    private static final int MAX_RESET_REQUESTS = 2;

    // Recent reset requests per account type and identifier. Kept in memory, so the limit
    // applies per running server instance.
    private final Map<String, Deque<Instant>> recentRequests = new ConcurrentHashMap<>();

    private final PasswordResetTokenRepository tokens;
    private final TenantAccountService tenantAccounts;
    private final TenantRepository tenants;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final NotificationService notifications;
    private final SecureRandom random = new SecureRandom();

    @Value("${rentflow.frontend.base-url}")
    private String frontendBaseUrl;

    public PasswordResetService(
            PasswordResetTokenRepository tokens,
            TenantAccountService tenantAccounts,
            TenantRepository tenants,
            UserRepository users,
            PasswordEncoder encoder,
            NotificationService notifications) {
        this.tokens = tokens;
        this.tenantAccounts = tenantAccounts;
        this.tenants = tenants;
        this.users = users;
        this.encoder = encoder;
        this.notifications = notifications;
    }

    /**
     * Returns false when this identifier has already asked for MAX_RESET_REQUESTS links
     * from this IP address in the last RESET_WINDOW. Counts every request, whether or not an account matches,
     * so the limit can't be used to find out which details are registered.
     */
    public boolean allowResetRequest(String accountType, String identifier, String ipAddress) {
        String key = accountType + ":" + identifier.trim().toLowerCase() + ":" + ipAddress;
        Instant now = Instant.now();
        Instant windowStart = now.minus(RESET_WINDOW);

        Deque<Instant> recent = recentRequests.computeIfAbsent(key, k -> new ArrayDeque<>());
        synchronized (recent) {
            while (!recent.isEmpty() && recent.peekFirst().isBefore(windowStart)) {
                recent.pollFirst();
            }
            if (recent.size() >= MAX_RESET_REQUESTS) {
                return false;
            }
            recent.addLast(now);
            return true;
        }
    }

    /**
     * Emails a reset link if the details match an account. The caller gets the same answer
     * either way, so this can't be used to check which phone numbers or emails are registered.
     */
    @Transactional
    public void requestReset(String accountType, String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return;
        }
        if (TENANT.equalsIgnoreCase(accountType)) {
            Optional<Tenant> found = tenantAccounts.findByIdentifier(identifier);
            found.filter(t -> t.getPasswordHash() != null).ifPresent(tenant -> {
                String raw = issue(TENANT, tenant.getId());
                notifications.notifyTenantByEmail(
                        tenant,
                        NotificationType.PASSWORD_RESET,
                        NotificationTemplates.passwordResetSubject(),
                        NotificationTemplates.passwordResetBody(tenant.getFirstName(), resetLink(TENANT, raw)));
            });
        } else if (LANDLORD.equalsIgnoreCase(accountType)) {
            String id = identifier.trim();
            Optional<User> found = id.contains("@") ? users.findByEmail(id) : users.findByUsername(id);
            found.filter(u -> u.getRole() == UserRole.LANDLORD).ifPresent(user -> {
                String raw = issue(LANDLORD, user.getId());
                notifications.notifyEmailAddress(
                        user.getEmail(),
                        NotificationType.PASSWORD_RESET,
                        NotificationTemplates.passwordResetSubject(),
                        NotificationTemplates.passwordResetBody(user.getFirstName(), resetLink(LANDLORD, raw)));
            });
        }
    }

    /** Sets a new password from a valid, unused, unexpired link. */
    @Transactional
    public void reset(String rawToken, String newPassword) {
        PasswordResetToken token = tokens.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("This reset link is not valid."));

        if (token.getUsedAt() != null || !token.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("This reset link has expired. Request a new one.");
        }

        if (TENANT.equals(token.getAccountType())) {
            Tenant tenant = tenants.findById(token.getAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            tenant.setPasswordHash(encoder.encode(newPassword));
        } else {
            User user = users.findById(token.getAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
            user.setPassword(encoder.encode(newPassword));
        }

        LocalDateTime now = LocalDateTime.now();
        token.setUsedAt(now);
        // A successful reset also retires any other links issued for the same account.
        tokens.findByAccountTypeAndAccountIdAndUsedAtIsNull(token.getAccountType(), token.getAccountId())
                .forEach(other -> other.setUsedAt(now));
    }

    // Retires older links for the account, then issues a new one. Returns the raw token.
    private String issue(String accountType, Long accountId) {
        LocalDateTime now = LocalDateTime.now();
        tokens.findByAccountTypeAndAccountIdAndUsedAtIsNull(accountType, accountId)
                .forEach(old -> old.setUsedAt(now));

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        PasswordResetToken token = new PasswordResetToken();
        token.setTokenHash(hash(raw));
        token.setAccountType(accountType);
        token.setAccountId(accountId);
        token.setExpiresAt(now.plus(VALIDITY));
        tokens.save(token);
        return raw;
    }

    private String resetLink(String accountType, String raw) {
        return frontendBaseUrl + "/#reset?type=" + accountType.toLowerCase() + "&token=" + raw;
    }

    private static String hash(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash reset token", e);
        }
    }
}

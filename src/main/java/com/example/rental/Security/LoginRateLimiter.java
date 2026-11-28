
package com.example.rental.security;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class LoginRateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final long WINDOW_MILLIS = 60_000;

    private final ConcurrentMap<String, AttemptWindow> ipAttempts =
            new ConcurrentHashMap<>();

    private final ConcurrentMap<String, AttemptWindow> accountAttempts =
            new ConcurrentHashMap<>();

    // IP-based limiting: count every login request.
    public boolean allowIp(String ipAddress) {
        AttemptWindow window = ipAttempts.computeIfAbsent(
                ipAddress, key -> new AttemptWindow()
        );

        return window.tryAcquire();
    }

    // Account-based limiting: check failed attempts.
    public boolean isAccountBlocked(String username) {
        AttemptWindow window = accountAttempts.get(username);

        return window != null && window.isLimitReached();
    }

    public void recordAccountFailure(String username) {
        AttemptWindow window = accountAttempts.computeIfAbsent(
                username, key -> new AttemptWindow()
        );

        window.recordFailure();
    }

    // Successful authentication resets account failures.
    public void resetAccountFailures(String username) {
        accountAttempts.remove(username);
    }

    private static class AttemptWindow {

        private long windowStart = System.currentTimeMillis();
        private int attempts = 0;

        synchronized boolean tryAcquire() {
            refreshIfExpired();

            if (attempts >= MAX_ATTEMPTS) {
                return false;
            }

            attempts++;
            return true;
        }

        synchronized boolean isLimitReached() {
            refreshIfExpired();
            return attempts >= MAX_ATTEMPTS;
        }

        synchronized void recordFailure() {
            refreshIfExpired();
            attempts++;
        }

        private void refreshIfExpired() {
            long now = System.currentTimeMillis();

            if (now - windowStart >= WINDOW_MILLIS) {
                windowStart = now;
                attempts = 0;
            }
        }
    }
}

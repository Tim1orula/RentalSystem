package com.example.rental.notification;

import java.time.Duration;

/** Exponential backoff: base, 2*base, 4*base, ... capped at max. Pure, no Spring. */
public final class RetryBackoff {

    private RetryBackoff() {}

    /**
     * @param attempt attempts already made (1 after the first try)
     * @return how long to wait before the next attempt
     */
    public static Duration delayAfter(int attempt, Duration base, Duration max) {
        int exponent = Math.max(0, Math.min(attempt - 1, 20));
        long millis = base.toMillis() * (1L << exponent);
        return Duration.ofMillis(Math.min(millis, max.toMillis()));
    }
}

package com.example.rental.notification;

/**
 * Why a notification failed. Each code says whether retrying can help.
 * The HTTP status the provider returned is kept alongside it, so the
 * landlord sees "403" next to "PROVIDER_FORBIDDEN" instead of a bare message.
 */
public enum NotificationErrorCode {

    /** The provider rejected the request body or parameters (HTTP 400). */
    INVALID_REQUEST(true),
    /** Number or address is missing or not in a valid format (checked locally). */
    INVALID_RECIPIENT(true),
    /** The provider refused the message for this account, e.g. unverified sender or trial recipient (HTTP 403). */
    PROVIDER_FORBIDDEN(true),
    /** The provider endpoint or resource was not found, usually a wrong base URL (HTTP 404). */
    PROVIDER_NOT_FOUND(true),
    /** No sender is configured for this channel. */
    CHANNEL_NOT_CONFIGURED(true),

    /** API key or credentials were rejected (HTTP 401). Fixing config and waiting for a retry can recover. */
    PROVIDER_AUTH_FAILED(false),
    /** Provider did not answer in time (HTTP 408). */
    PROVIDER_TIMEOUT(false),
    /** Too many requests (HTTP 429). */
    RATE_LIMITED(false),
    /** Provider is failing on its side (HTTP 5xx). */
    PROVIDER_UNAVAILABLE(false),
    /** Connection refused, DNS failure or read timeout before any response. */
    NETWORK_ERROR(false),
    /** Provider failure with no usable status code. */
    UNKNOWN(false),

    /** Skipped because the channel's circuit breaker is open. No attempt was made. */
    CIRCUIT_OPEN(false),
    /** Used all configured attempts. The cause is in the error code kept before the final failure. */
    RETRIES_EXHAUSTED(true);

    private final boolean permanent;

    NotificationErrorCode(boolean permanent) {
        this.permanent = permanent;
    }

    /** True when retrying the same message cannot succeed. */
    public boolean isPermanent() {
        return permanent;
    }

    /** Maps a provider's HTTP status to a code. Pure, so it can be tested without Spring. */
    public static NotificationErrorCode fromHttpStatus(int status) {
        return switch (status) {
            case 400 -> INVALID_REQUEST;
            case 401 -> PROVIDER_AUTH_FAILED;
            case 403 -> PROVIDER_FORBIDDEN;
            case 404 -> PROVIDER_NOT_FOUND;
            case 408 -> PROVIDER_TIMEOUT;
            case 422 -> INVALID_REQUEST;
            case 429 -> RATE_LIMITED;
            default -> status >= 500 && status <= 599 ? PROVIDER_UNAVAILABLE : UNKNOWN;
        };
    }
}

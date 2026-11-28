package com.example.rental.notification;

/** Base for a failed provider call. Carries the error code and the HTTP status, if there was one. */
public abstract class NotificationDeliveryException extends RuntimeException {

    private final NotificationErrorCode code;
    private final Integer httpStatus;

    protected NotificationDeliveryException(NotificationErrorCode code, Integer httpStatus, String message) {
        super(message);
        this.code = code;
        this.httpStatus = httpStatus;
    }

    public NotificationErrorCode getCode() {
        return code;
    }

    public Integer getHttpStatus() {
        return httpStatus;
    }

    /**
     * Builds the right exception for a provider HTTP error. Permanent codes
     * produce PermanentNotificationException, everything else is transient.
     */
    public static NotificationDeliveryException fromHttpStatus(int status, String provider, String detail) {
        NotificationErrorCode code = NotificationErrorCode.fromHttpStatus(status);
        String message = provider + " responded with HTTP " + status
                + (detail == null || detail.isBlank() ? "" : " (" + detail + ")");
        return code.isPermanent()
                ? new PermanentNotificationException(code, status, message)
                : new TransientNotificationException(code, status, message);
    }
}

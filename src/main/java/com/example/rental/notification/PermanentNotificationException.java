package com.example.rental.notification;

/** Retrying cannot help. The message fails once and does not count against the breaker. */
public class PermanentNotificationException extends NotificationDeliveryException {
    public PermanentNotificationException(NotificationErrorCode code, Integer httpStatus, String message) {
        super(code, httpStatus, message);
    }
}

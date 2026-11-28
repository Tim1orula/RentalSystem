package com.example.rental.notification;

/** May succeed on a later attempt. Counts against the breaker. */
public class TransientNotificationException extends NotificationDeliveryException {
    public TransientNotificationException(NotificationErrorCode code, Integer httpStatus, String message) {
        super(code, httpStatus, message);
    }
}

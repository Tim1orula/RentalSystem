package com.example.rental.notification;

import com.example.rental.entity.NotificationChannel;

/** A claimed notification, ready to send. Carries no entity so it can cross transactions. */
public record OutboundNotification(
        Long id,
        NotificationChannel channel,
        String recipient,
        String subject,
        String body,
        int attempt) {

    // The body can contain a live maintenance token, so keep it out of logs.
    @Override
    public String toString() {
        return "OutboundNotification[id=" + id + ", channel=" + channel
                + ", attempt=" + attempt + "]";
    }
}

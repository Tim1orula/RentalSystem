package com.example.rental.notification;

import com.example.rental.entity.NotificationChannel;

/** One delivery channel (SMS or email). Implementations must enforce their own timeouts. */
public interface NotificationSender {

    NotificationChannel channel();

    /**
     * @return the provider's reference for the accepted message
     * @throws PermanentNotificationException if retrying cannot help (bad address, rejected content)
     * @throws TransientNotificationException for anything that may succeed later
     */
    String send(OutboundNotification message);
}

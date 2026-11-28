package com.example.rental.dto;

import com.example.rental.entity.NotificationChannel;
import com.example.rental.entity.NotificationStatus;
import com.example.rental.entity.NotificationType;
import com.example.rental.notification.NotificationErrorCode;

import java.time.LocalDateTime;

/** Delivery status for a landlord. The message body is deliberately not included. */
public record NotificationResponse(
        Long id,
        NotificationType type,
        NotificationChannel channel,
        NotificationStatus status,
        int attempts,
        String lastError,
        NotificationErrorCode errorCode,
        Integer httpStatus,
        LocalDateTime createdAt,
        LocalDateTime sentAt) {}

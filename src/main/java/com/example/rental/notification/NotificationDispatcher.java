package com.example.rental.notification;

import com.example.rental.entity.NotificationChannel;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Background worker that delivers queued notifications.
 *
 * Resilience:
 *  - Outbox retries with exponential backoff, up to max-attempts.
 *  - One circuit breaker per channel. While it is open, messages are deferred
 *    without using an attempt.
 *  - Permanent errors fail once and do not count against the breaker.
 */
@Component
public class NotificationDispatcher {

    private static final Logger log = LoggerFactory.getLogger(NotificationDispatcher.class);

    private final NotificationOutbox outbox;
    private final int batchSize;
    private final Duration breakerOpen;
    private final Map<NotificationChannel, NotificationSender> senders =
            new EnumMap<>(NotificationChannel.class);
    private final Map<NotificationChannel, CircuitBreaker> breakers =
            new EnumMap<>(NotificationChannel.class);

    public NotificationDispatcher(
            NotificationOutbox outbox,
            List<NotificationSender> senderBeans,
            @Value("${rentflow.notifications.batch-size:20}") int batchSize,
            @Value("${rentflow.notifications.breaker-open-seconds:60}") long breakerOpenSeconds) {
        this.outbox = outbox;
        this.batchSize = batchSize;
        this.breakerOpen = Duration.ofSeconds(breakerOpenSeconds);

        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50f)
                .slidingWindowSize(10)
                .minimumNumberOfCalls(5)
                .waitDurationInOpenState(breakerOpen)
                .ignoreExceptions(PermanentNotificationException.class)
                .build();

        for (NotificationSender sender : senderBeans) {
            senders.put(sender.channel(), sender);
            breakers.put(sender.channel(), CircuitBreaker.of(
                    "notification-" + sender.channel().name().toLowerCase(), config));
        }
    }

    @Scheduled(
            fixedDelayString = "${rentflow.notifications.dispatch-interval-ms:5000}",
            initialDelayString = "${rentflow.notifications.dispatch-initial-delay-ms:10000}")
    @SchedulerLock(name = "notificationDispatch", lockAtMostFor = "PT1M", lockAtLeastFor = "PT2S")
    public void dispatchDue() {
        List<OutboundNotification> batch;
        try {
            batch = outbox.claimDue(batchSize);
        } catch (RuntimeException e) {
            log.error("Could not claim due notifications: {}", e.getClass().getSimpleName());
            return;
        }

        for (OutboundNotification message : batch) {
            deliver(message);
        }
    }

    void deliver(OutboundNotification message) {
        NotificationSender sender = senders.get(message.channel());

        if (sender == null) {
            recordFailure(message, NotificationErrorCode.CHANNEL_NOT_CONFIGURED, null,
                    "No sender is enabled for " + message.channel());
            return;
        }

        String providerReference;
        try {
            providerReference = breakers.get(message.channel())
                    .executeSupplier(() -> sender.send(message));
        } catch (CallNotPermittedException e) {
            try {
                outbox.deferWhileCircuitOpen(message.id(), breakerOpen);
                log.warn("Notification {} via {} deferred: circuit open", message.id(), message.channel());
            } catch (RuntimeException ex) {
                log.error("Could not defer notification {}: {}", message.id(), ex.getClass().getSimpleName());
            }
            return;
        } catch (NotificationDeliveryException e) {
            recordFailure(message, e.getCode(), e.getHttpStatus(), e.getMessage());
            return;
        } catch (RuntimeException e) {
            recordFailure(message, NotificationErrorCode.UNKNOWN, null,
                    "Unexpected error: " + e.getClass().getSimpleName());
            return;
        }

        try {
            outbox.markSent(message.id(), providerReference);
            log.info("Sent notification {} via {}", message.id(), message.channel());
        } catch (RuntimeException e) {
            // Left SENDING; it becomes due again after the claim timeout.
            log.error("Sent notification {} but could not record it: {}",
                    message.id(), e.getClass().getSimpleName());
        }
    }

    private void recordFailure(OutboundNotification message, NotificationErrorCode code,
            Integer httpStatus, String error) {
        try {
            outbox.recordFailure(message.id(), code, httpStatus, error);
            log.warn("Notification {} via {} failed: code={} http={} permanent={} : {}",
                    message.id(), message.channel(), code, httpStatus, code.isPermanent(), error);
        } catch (RuntimeException e) {
            log.error("Could not record failure for notification {}: {}",
                    message.id(), e.getClass().getSimpleName());
        }
    }
}

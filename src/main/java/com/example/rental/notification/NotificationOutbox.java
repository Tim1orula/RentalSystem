package com.example.rental.notification;

import com.example.rental.entity.Notification;
import com.example.rental.entity.NotificationStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Database state changes for the outbox. Each method is its own short
 * transaction, so no database transaction is held open while a provider is called.
 */
@Service
public class NotificationOutbox {

    private final NotificationRepository repository;
    private final Duration claimTimeout;
    private final int maxAttempts;
    private final Duration retryBase;
    private final Duration retryMax;

    public NotificationOutbox(
            NotificationRepository repository,
            @Value("${rentflow.notifications.claim-timeout-seconds:120}") long claimTimeoutSeconds,
            @Value("${rentflow.notifications.max-attempts:6}") int maxAttempts,
            @Value("${rentflow.notifications.retry-base-seconds:30}") long retryBaseSeconds,
            @Value("${rentflow.notifications.retry-max-seconds:3600}") long retryMaxSeconds) {
        this.repository = repository;
        this.claimTimeout = Duration.ofSeconds(claimTimeoutSeconds);
        this.maxAttempts = maxAttempts;
        this.retryBase = Duration.ofSeconds(retryBaseSeconds);
        this.retryMax = Duration.ofSeconds(retryMaxSeconds);
    }

    /** Claims up to batchSize due messages, marking them SENDING and counting the attempt. */
    @Transactional
    public List<OutboundNotification> claimDue(int batchSize) {
        LocalDateTime now = LocalDateTime.now();
        List<Long> ids = repository.lockDueIds(now, batchSize);

        List<OutboundNotification> claimed = new ArrayList<>();
        if (ids.isEmpty()) {
            return claimed;
        }

        for (Notification n : repository.findAllById(ids)) {
            // A message that keeps crashing workers must not loop forever.
            if (n.getAttempts() >= maxAttempts) {
                n.setLastErrorCode(NotificationErrorCode.RETRIES_EXHAUSTED);
                finish(n, NotificationStatus.FAILED,
                        "Gave up after " + n.getAttempts() + " attempts");
                continue;
            }

            n.setStatus(NotificationStatus.SENDING);
            n.setAttempts(n.getAttempts() + 1);
            n.setClaimedUntil(now.plus(claimTimeout));

            claimed.add(new OutboundNotification(
                    n.getId(), n.getChannel(), n.getRecipient(),
                    n.getSubject(), n.getMessageBody(), n.getAttempts()));
        }
        return claimed;
    }

    @Transactional
    public void markSent(Long id, String providerReference) {
        Notification n = find(id);
        n.setStatus(NotificationStatus.SENT);
        n.setSentAt(LocalDateTime.now());
        n.setProviderReference(truncate(providerReference, 150));
        n.setLastError(null);
        n.setLastErrorCode(null);
        n.setLastHttpStatus(null);
        n.setClaimedUntil(null);
        n.setMessageBody(MessageRedactor.redactLinkTokens(n.getMessageBody()));
    }

    /**
     * Records a failed attempt. Permanent codes end as FAILED. Transient codes
     * are rescheduled with backoff until the attempts run out.
     */
    @Transactional
    public void recordFailure(Long id, NotificationErrorCode code, Integer httpStatus, String error) {
        Notification n = find(id);
        n.setLastErrorCode(code);
        n.setLastHttpStatus(httpStatus);
        n.setLastError(truncate(error, 500));
        n.setClaimedUntil(null);

        if (code.isPermanent() || n.getAttempts() >= maxAttempts) {
            String reason = code.isPermanent()
                    ? error
                    : "Gave up after " + n.getAttempts() + " attempts: " + error;
            finish(n, NotificationStatus.FAILED, reason);
        } else {
            n.setStatus(NotificationStatus.PENDING);
            n.setNextAttemptAt(LocalDateTime.now().plus(
                    RetryBackoff.delayAfter(n.getAttempts(), retryBase, retryMax)));
        }
    }

    /**
     * The circuit breaker blocked the call, so no attempt happened. Give the
     * attempt back and try again after the breaker's open period.
     */
    @Transactional
    public void deferWhileCircuitOpen(Long id, Duration wait) {
        Notification n = find(id);
        n.setAttempts(Math.max(0, n.getAttempts() - 1));
        n.setStatus(NotificationStatus.PENDING);
        n.setNextAttemptAt(LocalDateTime.now().plus(wait));
        n.setLastErrorCode(NotificationErrorCode.CIRCUIT_OPEN);
        n.setLastHttpStatus(null);
        n.setLastError("Skipped: circuit breaker open for this channel");
        n.setClaimedUntil(null);
    }

    /** Puts a failed message back in the queue for a fresh set of attempts. */
    @Transactional
    public void requeue(Long id) {
        Notification n = find(id);
        n.setStatus(NotificationStatus.PENDING);
        n.setAttempts(0);
        n.setNextAttemptAt(LocalDateTime.now());
        n.setLastError(null);
        n.setLastErrorCode(null);
        n.setLastHttpStatus(null);
        n.setClaimedUntil(null);
    }

    private void finish(Notification n, NotificationStatus status, String error) {
        n.setStatus(status);
        n.setLastError(truncate(error, 500));
        n.setClaimedUntil(null);
        n.setMessageBody(MessageRedactor.redactLinkTokens(n.getMessageBody()));
    }

    private Notification find(Long id) {
        return repository.findById(id).orElseThrow(() ->
                new IllegalStateException("Notification " + id + " no longer exists"));
    }

    private static String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}

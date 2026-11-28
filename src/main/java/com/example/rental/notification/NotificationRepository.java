package com.example.rental.notification;

import com.example.rental.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Locks due rows and skips rows another dispatcher already holds, so several
     * app instances can dispatch concurrently without sending the same message twice.
     * Also picks up SENDING rows whose claim expired (a worker crashed mid-send).
     */
    @Query(value = """
            SELECT n.id FROM notifications n
            WHERE (n.status = 'PENDING' AND n.next_attempt_at <= :now)
               OR (n.status = 'SENDING' AND n.claimed_until < :now)
            ORDER BY n.next_attempt_at, n.id
            LIMIT :limit
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<Long> lockDueIds(@Param("now") LocalDateTime now, @Param("limit") int limit);

    List<Notification> findTop50ByTenantIdOrderByCreatedAtDesc(Long tenantId);
}

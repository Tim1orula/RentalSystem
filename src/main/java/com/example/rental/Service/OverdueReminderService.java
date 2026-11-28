package com.example.rental.service;

import com.example.rental.entity.*;
import com.example.rental.notification.NotificationService;
import com.example.rental.notification.NotificationTemplates;
import com.example.rental.repository.RentChargeRepository;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

// Reminds tenants about unpaid charges that are past due. Runs at 08:00 on the 7th, 10th
// and 15th of each month. A charge is reminded once per run.
@Service
public class OverdueReminderService {

    private final RentChargeRepository charges;
    private final NotificationService notifications;

    public OverdueReminderService(RentChargeRepository charges, NotificationService notifications) {
        this.charges = charges;
        this.notifications = notifications;
    }

    @Scheduled(cron = "0 0 8 7,10,15 * *")
    @SchedulerLock(name = "overdueReminders", lockAtMostFor = "PT30M")
    @Transactional
    public void remindOverdueCharges() {
        LocalDate today = LocalDate.now();

        List<RentCharge> overdue = charges.findByStatusInAndDueDateBefore(
                List.of(ChargeStatus.UNPAID, ChargeStatus.PARTIALLY_PAID), today);

        for (RentCharge charge : overdue) {
            // Already reminded during this run's day, for example if the job was restarted.
            if (charge.getLastReminderAt() != null && charge.getLastReminderAt().toLocalDate().equals(today)) {
                continue;
            }
            Lease lease = charge.getLease();
            Tenant tenant = lease.getTenant();
            notifications.notifyTenant(
                    tenant,
                    lease,
                    NotificationType.PAYMENT_OVERDUE,
                    NotificationTemplates.overdueSubject(),
                    NotificationTemplates.overdueBody(
                            tenant.getFirstName(),
                            charge.getAmount().toPlainString(),
                            lease.getUnit().getUnitNumber(),
                            charge.getDueDate(),
                            charge.getDescription()));
            charge.setLastReminderAt(LocalDateTime.now());
        }
    }
}

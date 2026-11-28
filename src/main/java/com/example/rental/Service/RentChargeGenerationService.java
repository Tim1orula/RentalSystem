package com.example.rental.service;

import com.example.rental.entity.Landlord;
import com.example.rental.entity.Lease;
import com.example.rental.entity.LeaseStatus;
import com.example.rental.entity.RentFrequency;
import com.example.rental.exception.ResourceNotFoundException;
import com.example.rental.repository.LandlordRepository;
import com.example.rental.repository.LeaseRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * Creates the rent charges that fall due on active leases, so landlords
 * do not have to enter them by hand each month.
 *
 * A charge is created for every period that has started on or before
 * today and is not already covered. Periods follow the same rule the
 * initial charge uses: the first period starts on the lease start date
 * and covers one rent frequency (1, 3 or 12 months).
 */
@Service
public class RentChargeGenerationService {

    private static final Logger log =
            LoggerFactory.getLogger(RentChargeGenerationService.class);

    private final LeaseRepository leaseRepository;
    private final LandlordRepository landlordRepository;
    private final RentChargeService rentChargeService;

    public RentChargeGenerationService(
            LeaseRepository leaseRepository,
            LandlordRepository landlordRepository,
            RentChargeService rentChargeService) {
        this.leaseRepository = leaseRepository;
        this.landlordRepository = landlordRepository;
        this.rentChargeService = rentChargeService;
    }

    /** Runs every night at 01:00 for all active leases. */
    @Scheduled(cron = "0 0 1 * * *")
    public void generateForAllActiveLeases() {
        LocalDate today = LocalDate.now();
        int created = 0;

        for (Lease lease : leaseRepository.findByStatus(LeaseStatus.ACTIVE)) {
            created += generateSafely(lease, today);
        }

        log.info("Rent charge generation created {} charge(s)", created);
    }

    /** Landlord action: generates any due charges for their own leases now. */
    public int generateForCurrentLandlord() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        Landlord landlord = landlordRepository.findByUserUsername(username)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Landlord profile not found"));

        LocalDate today = LocalDate.now();
        int created = 0;

        for (Lease lease : leaseRepository.findByUnitPropertyLandlordId(
                landlord.getId())) {
            if (lease.getStatus() == LeaseStatus.ACTIVE) {
                created += generateSafely(lease, today);
            }
        }

        return created;
    }

    // One bad lease should not stop the others from being processed.
    private int generateSafely(Lease lease, LocalDate today) {
        try {
            return generateForLease(lease, today);
        } catch (RuntimeException e) {
            log.warn("Could not generate rent charges for lease {}: {}",
                    lease.getId(), e.getMessage());
            return 0;
        }
    }

    private int generateForLease(Lease lease, LocalDate today) {
        int monthsPerPeriod = monthsPerPeriod(lease.getRentFrequency());
        int created = 0;

        for (int k = 1; ; k++) {
            LocalDate periodStart =
                    lease.getStartDate().plusMonths((long) k * monthsPerPeriod);

            if (periodStart.isAfter(today)) {
                break;
            }
            if (lease.getEndDate() != null
                    && periodStart.isAfter(lease.getEndDate())) {
                break;
            }

            LocalDate periodEnd =
                    periodStart.plusMonths(monthsPerPeriod).minusDays(1);

            if (rentChargeService.createGeneratedCharge(
                    lease.getId(), periodStart, periodEnd,
                    lease.getRentAmount()) != null) {
                created++;
            }
        }

        return created;
    }

    private int monthsPerPeriod(RentFrequency frequency) {
        return switch (frequency) {
            case MONTHLY -> 1;
            case QUARTERLY -> 3;
            case YEARLY -> 12;
        };
    }
}

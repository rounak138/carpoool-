package com.carpool.ride.scheduler;

import com.carpool.ride.service.RideScheduleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Background scheduler that automatically generates individual Ride instances
 * from active recurring schedules.
 */
@Component
public class RideScheduleScheduler {

    private static final Logger log = LoggerFactory.getLogger(RideScheduleScheduler.class);

    private final RideScheduleService scheduleService;
    private final int daysAhead;

    public RideScheduleScheduler(
            RideScheduleService scheduleService,
            @Value("${app.scheduling.days-ahead:7}") int daysAhead) {
        this.scheduleService = scheduleService;
        this.daysAhead = daysAhead;
    }

    /**
     * Executes daily at 00:00 (midnight) to scan all active schedules
     * and materialize upcoming ride instances.
     */
    @Scheduled(cron = "${app.scheduling.ride-generation-cron:0 0 0 * * *}")
    public void generateRecurringRides() {
        log.info("Starting automated recurring ride generation job ({} days window)...", daysAhead);
        int generated = scheduleService.generateRidesForAllActiveSchedules(daysAhead);
        log.info("Completed automated ride generation. Total new rides created: {}", generated);
    }
}


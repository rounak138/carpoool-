package com.carpool.request.scheduler;

import com.carpool.request.service.RequestExpiryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Background scheduler that periodically runs to expire unanswered booking requests.
 * By default runs every 60 seconds (configurable via properties).
 */
@Component
@ConditionalOnProperty(name = "carpool.scheduler.request-expiry.enabled", havingValue = "true", matchIfMissing = true)
public class RequestExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(RequestExpiryScheduler.class);

    private final RequestExpiryService requestExpiryService;

    public RequestExpiryScheduler(RequestExpiryService requestExpiryService) {
        this.requestExpiryService = requestExpiryService;
    }

    /**
     * Executes every 60 seconds to detect requests whose 15-minute SLA has elapsed.
     */
    @Scheduled(fixedRateString = "${carpool.scheduler.request-expiry.fixed-rate-ms:60000}")
    public void sweepExpiredRequests() {
        log.debug("RequestExpiryScheduler: Initiating sweep for expired booking requests...");
        try {
            int expiredCount = requestExpiryService.expirePendingRequests();
            if (expiredCount > 0) {
                log.info("RequestExpiryScheduler: Successfully expired {} unanswered requests.", expiredCount);
            }
        } catch (Exception ex) {
            log.error("RequestExpiryScheduler: Error occurred during request expiration sweep", ex);
        }
    }
}


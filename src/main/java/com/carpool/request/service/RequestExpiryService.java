package com.carpool.request.service;

import com.carpool.request.entity.RequestStatus;
import com.carpool.request.repository.RequestRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service responsible for identifying and transitioning overdue PENDING booking requests
 * to EXPIRED status in accordance with the 15-minute SLA.
 */
@Service
public class RequestExpiryService {

    private static final Logger log = LoggerFactory.getLogger(RequestExpiryService.class);

    private final RequestRepository requestRepository;

    public RequestExpiryService(RequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    /**
     * Finds and marks all PENDING requests whose expiresAt timestamp is in the past as EXPIRED.
     * Uses a single bulk database update query with @Modifying(clearAutomatically = true).
     *
     * @return Number of requests transitioned to EXPIRED.
     */
    @Transactional
    public int expirePendingRequests() {
        LocalDateTime now = LocalDateTime.now();
        int expiredCount = requestRepository.bulkExpirePendingRequests(
                RequestStatus.PENDING,
                RequestStatus.EXPIRED,
                now
        );

        if (expiredCount > 0) {
            log.info("RequestExpiryService: Automatically expired {} pending booking requests exceeding the 15-minute SLA at {}",
                    expiredCount, now);
        } else {
            log.debug("RequestExpiryService: No overdue pending requests found to expire at {}", now);
        }

        return expiredCount;
    }
}


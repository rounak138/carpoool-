package com.carpool.request.entity;

/**
 * Status of a passenger's booking request for a ride.
 */
public enum RequestStatus {
    /**
     * Request submitted by passenger, awaiting driver response.
     */
    PENDING,

    /**
     * Request accepted by driver; seat has been deducted from the ride.
     */
    ACCEPTED,

    /**
     * Request rejected by driver.
     */
    REJECTED,

    /**
     * Request expired because driver did not respond within the 15-minute SLA.
     */
    EXPIRED,

    /**
     * Request cancelled by passenger (if previously accepted, seat is returned).
     */
    CANCELLED
}


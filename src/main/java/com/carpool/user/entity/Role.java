package com.carpool.user.entity;

/**
 * Roles assignable to users in the carpool system.
 * - DRIVER: Can register vehicles, post rides, manage booking requests.
 * - RIDER: Can search matching rides and submit booking requests.
 * - BOTH: Has privileges of both Driver and Rider.
 */
public enum Role {
    DRIVER,
    RIDER,
    BOTH
}


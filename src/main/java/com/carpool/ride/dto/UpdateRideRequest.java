package com.carpool.ride.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;

import java.time.LocalDateTime;

/**
 * Request payload for modifying an existing scheduled ride.
 */
public class UpdateRideRequest {

    @Future(message = "Departure time must be in the future")
    private LocalDateTime departureTime;

    @Min(value = 1, message = "Available seats must be at least 1")
    private Integer availableSeats;

    public UpdateRideRequest() {
    }

    public UpdateRideRequest(LocalDateTime departureTime, Integer availableSeats) {
        this.departureTime = departureTime;
        this.availableSeats = availableSeats;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }
}


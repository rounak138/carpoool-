package com.carpool.request.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request payload for creating a booking request on a ride.
 */
public class CreateBookingRequest {

    @NotNull(message = "Ride ID is required")
    private Long rideId;

    @NotNull(message = "Requested seats is required")
    @Min(value = 1, message = "Must request at least 1 seat")
    @Max(value = 8, message = "Cannot request more than 8 seats")
    private Integer seatsRequested = 1;

    private String pickupLocationName;
    private Double pickupLatitude;
    private Double pickupLongitude;

    private String dropLocationName;
    private Double dropLatitude;
    private Double dropLongitude;

    public CreateBookingRequest() {
    }

    public CreateBookingRequest(Long rideId, Integer seatsRequested,
                                String pickupLocationName, Double pickupLatitude, Double pickupLongitude,
                                String dropLocationName, Double dropLatitude, Double dropLongitude) {
        this.rideId = rideId;
        this.seatsRequested = seatsRequested != null ? seatsRequested : 1;
        this.pickupLocationName = pickupLocationName;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.dropLocationName = dropLocationName;
        this.dropLatitude = dropLatitude;
        this.dropLongitude = dropLongitude;
    }

    // Getters and Setters
    public Long getRideId() {
        return rideId;
    }

    public void setRideId(Long rideId) {
        this.rideId = rideId;
    }

    public Integer getSeatsRequested() {
        return seatsRequested;
    }

    public void setSeatsRequested(Integer seatsRequested) {
        this.seatsRequested = seatsRequested;
    }

    public String getPickupLocationName() {
        return pickupLocationName;
    }

    public void setPickupLocationName(String pickupLocationName) {
        this.pickupLocationName = pickupLocationName;
    }

    public Double getPickupLatitude() {
        return pickupLatitude;
    }

    public void setPickupLatitude(Double pickupLatitude) {
        this.pickupLatitude = pickupLatitude;
    }

    public Double getPickupLongitude() {
        return pickupLongitude;
    }

    public void setPickupLongitude(Double pickupLongitude) {
        this.pickupLongitude = pickupLongitude;
    }

    public String getDropLocationName() {
        return dropLocationName;
    }

    public void setDropLocationName(String dropLocationName) {
        this.dropLocationName = dropLocationName;
    }

    public Double getDropLatitude() {
        return dropLatitude;
    }

    public void setDropLatitude(Double dropLatitude) {
        this.dropLatitude = dropLatitude;
    }

    public Double getDropLongitude() {
        return dropLongitude;
    }

    public void setDropLongitude(Double dropLongitude) {
        this.dropLongitude = dropLongitude;
    }
}


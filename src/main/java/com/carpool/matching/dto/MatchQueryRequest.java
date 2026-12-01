package com.carpool.matching.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Request payload submitted by a passenger seeking matching rides along their travel route.
 */
public class MatchQueryRequest {

    private String pickupLocationName;

    @NotNull(message = "Pickup latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90.0")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90.0")
    private Double pickupLatitude;

    @NotNull(message = "Pickup longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180.0")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180.0")
    private Double pickupLongitude;

    private String dropLocationName;

    @NotNull(message = "Drop latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90.0")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90.0")
    private Double dropLatitude;

    @NotNull(message = "Drop longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180.0")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180.0")
    private Double dropLongitude;

    @NotNull(message = "Preferred departure time is required")
    private LocalDateTime preferredDepartureTime;

    @Min(value = 5, message = "Time window must be at least 5 minutes")
    private Integer timeWindowMinutes = 60;

    @Min(value = 1, message = "Seats needed must be at least 1")
    private Integer seatsNeeded = 1;

    private Double maxDetourKm;

    public MatchQueryRequest() {
    }

    public MatchQueryRequest(String pickupLocationName, Double pickupLatitude, Double pickupLongitude,
                             String dropLocationName, Double dropLatitude, Double dropLongitude,
                             LocalDateTime preferredDepartureTime, Integer timeWindowMinutes,
                             Integer seatsNeeded, Double maxDetourKm) {
        this.pickupLocationName = pickupLocationName;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.dropLocationName = dropLocationName;
        this.dropLatitude = dropLatitude;
        this.dropLongitude = dropLongitude;
        this.preferredDepartureTime = preferredDepartureTime;
        this.timeWindowMinutes = timeWindowMinutes != null ? timeWindowMinutes : 60;
        this.seatsNeeded = seatsNeeded != null ? seatsNeeded : 1;
        this.maxDetourKm = maxDetourKm;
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

    public LocalDateTime getPreferredDepartureTime() {
        return preferredDepartureTime;
    }

    public void setPreferredDepartureTime(LocalDateTime preferredDepartureTime) {
        this.preferredDepartureTime = preferredDepartureTime;
    }

    public Integer getTimeWindowMinutes() {
        return timeWindowMinutes;
    }

    public void setTimeWindowMinutes(Integer timeWindowMinutes) {
        this.timeWindowMinutes = timeWindowMinutes;
    }

    public Integer getSeatsNeeded() {
        return seatsNeeded;
    }

    public void setSeatsNeeded(Integer seatsNeeded) {
        this.seatsNeeded = seatsNeeded;
    }

    public Double getMaxDetourKm() {
        return maxDetourKm;
    }

    public void setMaxDetourKm(Double maxDetourKm) {
        this.maxDetourKm = maxDetourKm;
    }
}


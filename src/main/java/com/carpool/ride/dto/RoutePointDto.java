package com.carpool.ride.dto;

import com.carpool.ride.entity.RoutePoint;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/**
 * DTO representing an intermediate waypoint coordinate along a route.
 */
public class RoutePointDto {

    private Integer sequenceOrder;
    private String locationName;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90.0")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90.0")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180.0")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180.0")
    private Double longitude;

    public RoutePointDto() {
    }

    public RoutePointDto(Integer sequenceOrder, String locationName, Double latitude, Double longitude) {
        this.sequenceOrder = sequenceOrder;
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public static RoutePointDto fromEntity(RoutePoint point) {
        return new RoutePointDto(
                point.getSequenceOrder(),
                point.getLocationName(),
                point.getLatitude(),
                point.getLongitude()
        );
    }

    public Integer getSequenceOrder() {
        return sequenceOrder;
    }

    public void setSequenceOrder(Integer sequenceOrder) {
        this.sequenceOrder = sequenceOrder;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}


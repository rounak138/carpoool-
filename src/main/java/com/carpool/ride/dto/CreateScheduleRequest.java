package com.carpool.ride.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

/**
 * Request payload for creating a recurring ride schedule.
 */
public class CreateScheduleRequest {

    @NotNull(message = "Vehicle ID is required")
    private Long vehicleId;

    @NotBlank(message = "Starting location name is required")
    @Size(max = 150, message = "Start location name cannot exceed 150 characters")
    private String startLocationName;

    @NotNull(message = "Starting latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90.0")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90.0")
    private Double startLatitude;

    @NotNull(message = "Starting longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180.0")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180.0")
    private Double startLongitude;

    @NotBlank(message = "Destination location name is required")
    @Size(max = 150, message = "Destination location name cannot exceed 150 characters")
    private String destinationLocationName;

    @NotNull(message = "Destination latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90.0")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90.0")
    private Double destinationLatitude;

    @NotNull(message = "Destination longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180.0")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180.0")
    private Double destinationLongitude;

    @NotNull(message = "Departure time is required (e.g. 06:00:00)")
    private LocalTime departureTime;

    @NotNull(message = "Available seats is required")
    @Min(value = 1, message = "Available seats must be at least 1")
    private Integer availableSeats;

    @NotEmpty(message = "At least one recurring day of the week must be selected")
    private Set<DayOfWeek> recurringDays;

    private LocalDate startDate;
    private LocalDate endDate;

    public CreateScheduleRequest() {
    }

    public CreateScheduleRequest(Long vehicleId, String startLocationName, Double startLatitude,
                                 Double startLongitude, String destinationLocationName, Double destinationLatitude,
                                 Double destinationLongitude, LocalTime departureTime, Integer availableSeats,
                                 Set<DayOfWeek> recurringDays, LocalDate startDate, LocalDate endDate) {
        this.vehicleId = vehicleId;
        this.startLocationName = startLocationName;
        this.startLatitude = startLatitude;
        this.startLongitude = startLongitude;
        this.destinationLocationName = destinationLocationName;
        this.destinationLatitude = destinationLatitude;
        this.destinationLongitude = destinationLongitude;
        this.departureTime = departureTime;
        this.availableSeats = availableSeats;
        this.recurringDays = recurringDays;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getStartLocationName() {
        return startLocationName;
    }

    public void setStartLocationName(String startLocationName) {
        this.startLocationName = startLocationName;
    }

    public Double getStartLatitude() {
        return startLatitude;
    }

    public void setStartLatitude(Double startLatitude) {
        this.startLatitude = startLatitude;
    }

    public Double getStartLongitude() {
        return startLongitude;
    }

    public void setStartLongitude(Double startLongitude) {
        this.startLongitude = startLongitude;
    }

    public String getDestinationLocationName() {
        return destinationLocationName;
    }

    public void setDestinationLocationName(String destinationLocationName) {
        this.destinationLocationName = destinationLocationName;
    }

    public Double getDestinationLatitude() {
        return destinationLatitude;
    }

    public void setDestinationLatitude(Double destinationLatitude) {
        this.destinationLatitude = destinationLatitude;
    }

    public Double getDestinationLongitude() {
        return destinationLongitude;
    }

    public void setDestinationLongitude(Double destinationLongitude) {
        this.destinationLongitude = destinationLongitude;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }

    public Set<DayOfWeek> getRecurringDays() {
        return recurringDays;
    }

    public void setRecurringDays(Set<DayOfWeek> recurringDays) {
        this.recurringDays = recurringDays;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}


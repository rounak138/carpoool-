package com.carpool.ride.dto;

import com.carpool.ride.entity.RideSchedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

/**
 * Detailed response DTO for recurring ride schedules.
 */
public class ScheduleResponse {

    private Long id;
    private Long driverId;
    private String driverName;
    private Long vehicleId;
    private String vehicleModel;
    private String vehiclePlate;
    private String startLocationName;
    private Double startLatitude;
    private Double startLongitude;
    private String destinationLocationName;
    private Double destinationLatitude;
    private Double destinationLongitude;
    private LocalTime departureTime;
    private Integer availableSeats;
    private Set<DayOfWeek> recurringDays;
    private boolean active;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;

    public ScheduleResponse() {
    }

    public ScheduleResponse(Long id, Long driverId, String driverName, Long vehicleId, String vehicleModel,
                            String vehiclePlate, String startLocationName, Double startLatitude,
                            Double startLongitude, String destinationLocationName, Double destinationLatitude,
                            Double destinationLongitude, LocalTime departureTime, Integer availableSeats,
                            Set<DayOfWeek> recurringDays, boolean active, LocalDate startDate,
                            LocalDate endDate, LocalDateTime createdAt) {
        this.id = id;
        this.driverId = driverId;
        this.driverName = driverName;
        this.vehicleId = vehicleId;
        this.vehicleModel = vehicleModel;
        this.vehiclePlate = vehiclePlate;
        this.startLocationName = startLocationName;
        this.startLatitude = startLatitude;
        this.startLongitude = startLongitude;
        this.destinationLocationName = destinationLocationName;
        this.destinationLatitude = destinationLatitude;
        this.destinationLongitude = destinationLongitude;
        this.departureTime = departureTime;
        this.availableSeats = availableSeats;
        this.recurringDays = recurringDays;
        this.active = active;
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdAt = createdAt;
    }

    public static ScheduleResponse fromEntity(RideSchedule schedule) {
        return new ScheduleResponse(
                schedule.getId(),
                schedule.getDriver().getId(),
                schedule.getDriver().getFullName(),
                schedule.getVehicle().getId(),
                schedule.getVehicle().getModel(),
                schedule.getVehicle().getRegistrationNumber(),
                schedule.getStartLocationName(),
                schedule.getStartLatitude(),
                schedule.getStartLongitude(),
                schedule.getDestinationLocationName(),
                schedule.getDestinationLatitude(),
                schedule.getDestinationLongitude(),
                schedule.getDepartureTime(),
                schedule.getAvailableSeats(),
                schedule.getRecurringDays(),
                schedule.isActive(),
                schedule.getStartDate(),
                schedule.getEndDate(),
                schedule.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }

    public void setVehicleModel(String vehicleModel) {
        this.vehicleModel = vehicleModel;
    }

    public String getVehiclePlate() {
        return vehiclePlate;
    }

    public void setVehiclePlate(String vehiclePlate) {
        this.vehiclePlate = vehiclePlate;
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}


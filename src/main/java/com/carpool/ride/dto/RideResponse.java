package com.carpool.ride.dto;

import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RideStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Detailed response DTO for a ride.
 */
public class RideResponse {

    private Long id;
    private Long driverId;
    private String driverName;
    private Double driverRating;
    private Long vehicleId;
    private String vehicleModel;
    private String vehicleRegistrationNumber;
    private String startLocationName;
    private Double startLatitude;
    private Double startLongitude;
    private String destinationLocationName;
    private Double destinationLatitude;
    private Double destinationLongitude;
    private LocalDateTime departureTime;
    private Integer totalSeats;
    private Integer availableSeats;
    private RideStatus status;
    private List<RoutePointDto> waypoints;
    private LocalDateTime createdAt;

    public RideResponse() {
    }

    public RideResponse(Long id, Long driverId, String driverName, Double driverRating, Long vehicleId,
                        String vehicleModel, String vehicleRegistrationNumber, String startLocationName,
                        Double startLatitude, Double startLongitude, String destinationLocationName,
                        Double destinationLatitude, Double destinationLongitude, LocalDateTime departureTime,
                        Integer totalSeats, Integer availableSeats, RideStatus status,
                        List<RoutePointDto> waypoints, LocalDateTime createdAt) {
        this.id = id;
        this.driverId = driverId;
        this.driverName = driverName;
        this.driverRating = driverRating;
        this.vehicleId = vehicleId;
        this.vehicleModel = vehicleModel;
        this.vehicleRegistrationNumber = vehicleRegistrationNumber;
        this.startLocationName = startLocationName;
        this.startLatitude = startLatitude;
        this.startLongitude = startLongitude;
        this.destinationLocationName = destinationLocationName;
        this.destinationLatitude = destinationLatitude;
        this.destinationLongitude = destinationLongitude;
        this.departureTime = departureTime;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.status = status;
        this.waypoints = waypoints;
        this.createdAt = createdAt;
    }

    public static RideResponse fromEntity(Ride ride) {
        List<RoutePointDto> waypointDtos = ride.getWaypoints() != null ?
                ride.getWaypoints().stream().map(RoutePointDto::fromEntity).toList() : List.of();

        return new RideResponse(
                ride.getId(),
                ride.getDriver().getId(),
                ride.getDriver().getFullName(),
                ride.getDriver().getAverageRating(),
                ride.getVehicle().getId(),
                ride.getVehicle().getModel(),
                ride.getVehicle().getRegistrationNumber(),
                ride.getStartLocationName(),
                ride.getStartLatitude(),
                ride.getStartLongitude(),
                ride.getDestinationLocationName(),
                ride.getDestinationLatitude(),
                ride.getDestinationLongitude(),
                ride.getDepartureTime(),
                ride.getTotalSeats(),
                ride.getAvailableSeats(),
                ride.getStatus(),
                waypointDtos,
                ride.getCreatedAt()
        );
    }

    // Getters and Setters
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

    public Double getDriverRating() {
        return driverRating;
    }

    public void setDriverRating(Double driverRating) {
        this.driverRating = driverRating;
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

    public String getVehicleRegistrationNumber() {
        return vehicleRegistrationNumber;
    }

    public void setVehicleRegistrationNumber(String vehicleRegistrationNumber) {
        this.vehicleRegistrationNumber = vehicleRegistrationNumber;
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

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalDateTime departureTime) {
        this.departureTime = departureTime;
    }

    public Integer getTotalSeats() {
        return totalSeats;
    }

    public void setTotalSeats(Integer totalSeats) {
        this.totalSeats = totalSeats;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }

    public RideStatus getStatus() {
        return status;
    }

    public void setStatus(RideStatus status) {
        this.status = status;
    }

    public List<RoutePointDto> getWaypoints() {
        return waypoints;
    }

    public void setWaypoints(List<RoutePointDto> waypoints) {
        this.waypoints = waypoints;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}


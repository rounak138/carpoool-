package com.carpool.request.dto;

import com.carpool.request.entity.RequestStatus;

import java.time.LocalDateTime;

/**
 * Standard response DTO for booking requests.
 */
public class BookingResponse {

    private Long id;
    private Long rideId;
    private Long driverId;
    private String driverName;
    private Long passengerId;
    private String passengerName;
    private Integer seatsRequested;
    private RequestStatus status;
    private String pickupLocationName;
    private Double pickupLatitude;
    private Double pickupLongitude;
    private String dropLocationName;
    private Double dropLatitude;
    private Double dropLongitude;
    private LocalDateTime requestedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime respondedAt;
    private String rejectionReason;

    public BookingResponse() {
    }

    public BookingResponse(Long id, Long rideId, Long driverId, String driverName,
                           Long passengerId, String passengerName, Integer seatsRequested,
                           RequestStatus status, String pickupLocationName, Double pickupLatitude,
                           Double pickupLongitude, String dropLocationName, Double dropLatitude,
                           Double dropLongitude, LocalDateTime requestedAt, LocalDateTime expiresAt,
                           LocalDateTime respondedAt, String rejectionReason) {
        this.id = id;
        this.rideId = rideId;
        this.driverId = driverId;
        this.driverName = driverName;
        this.passengerId = passengerId;
        this.passengerName = passengerName;
        this.seatsRequested = seatsRequested;
        this.status = status;
        this.pickupLocationName = pickupLocationName;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.dropLocationName = dropLocationName;
        this.dropLatitude = dropLatitude;
        this.dropLongitude = dropLongitude;
        this.requestedAt = requestedAt;
        this.expiresAt = expiresAt;
        this.respondedAt = respondedAt;
        this.rejectionReason = rejectionReason;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRideId() {
        return rideId;
    }

    public void setRideId(Long rideId) {
        this.rideId = rideId;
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

    public Long getPassengerId() {
        return passengerId;
    }

    public void setPassengerId(Long passengerId) {
        this.passengerId = passengerId;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public void setPassengerName(String passengerName) {
        this.passengerName = passengerName;
    }

    public Integer getSeatsRequested() {
        return seatsRequested;
    }

    public void setSeatsRequested(Integer seatsRequested) {
        this.seatsRequested = seatsRequested;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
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

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(LocalDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(LocalDateTime respondedAt) {
        this.respondedAt = respondedAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}


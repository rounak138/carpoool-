package com.carpool.request.entity;

import com.carpool.ride.entity.Ride;
import com.carpool.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity representing a passenger's seat booking request for a ride.
 * Includes concurrency control via optimistic locking (@Version)
 * and references both Ride and passenger User.
 */
@Entity
@Table(name = "ride_requests", indexes = {
        @Index(name = "idx_request_ride_id", columnList = "ride_id"),
        @Index(name = "idx_request_passenger_id", columnList = "passenger_id"),
        @Index(name = "idx_request_status", columnList = "status"),
        @Index(name = "idx_request_expires_at", columnList = "expires_at")
})
public class RideRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ride_id", nullable = false)
    private Ride ride;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "passenger_id", nullable = false)
    private User passenger;

    @Column(name = "seats_requested", nullable = false)
    private Integer seatsRequested = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private RequestStatus status = RequestStatus.PENDING;

    @Column(name = "pickup_location_name")
    private String pickupLocationName;

    @Column(name = "pickup_latitude")
    private Double pickupLatitude;

    @Column(name = "pickup_longitude")
    private Double pickupLongitude;

    @Column(name = "drop_location_name")
    private String dropLocationName;

    @Column(name = "drop_latitude")
    private Double dropLatitude;

    @Column(name = "drop_longitude")
    private Double dropLongitude;

    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Version
    @Column(name = "version")
    private Long version;

    public RideRequest() {
    }

    public RideRequest(Ride ride, User passenger, Integer seatsRequested,
                       String pickupLocationName, Double pickupLatitude, Double pickupLongitude,
                       String dropLocationName, Double dropLatitude, Double dropLongitude,
                       LocalDateTime requestedAt, LocalDateTime expiresAt) {
        this.ride = ride;
        this.passenger = passenger;
        this.seatsRequested = seatsRequested != null ? seatsRequested : 1;
        this.status = RequestStatus.PENDING;
        this.pickupLocationName = pickupLocationName;
        this.pickupLatitude = pickupLatitude;
        this.pickupLongitude = pickupLongitude;
        this.dropLocationName = dropLocationName;
        this.dropLatitude = dropLatitude;
        this.dropLongitude = dropLongitude;
        this.requestedAt = requestedAt != null ? requestedAt : LocalDateTime.now();
        this.expiresAt = expiresAt != null ? expiresAt : this.requestedAt.plusMinutes(15);
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(this.expiresAt);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Ride getRide() {
        return ride;
    }

    public void setRide(Ride ride) {
        this.ride = ride;
    }

    public User getPassenger() {
        return passenger;
    }

    public void setPassenger(User passenger) {
        this.passenger = passenger;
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

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}


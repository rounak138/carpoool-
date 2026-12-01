package com.carpool.fare.entity;

import com.carpool.request.entity.RideRequest;
import com.carpool.ride.entity.Ride;
import com.carpool.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity representing calculated fare for a passenger's confirmed ride booking.
 */
@Entity
@Table(name = "fares", indexes = {
        @Index(name = "idx_fare_request_id", columnList = "request_id"),
        @Index(name = "idx_fare_ride_id", columnList = "ride_id"),
        @Index(name = "idx_fare_passenger_id", columnList = "passenger_id")
})
public class Fare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "request_id", unique = true, nullable = false)
    private RideRequest request;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ride_id", nullable = false)
    private Ride ride;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "passenger_id", nullable = false)
    private User passenger;

    @Column(name = "distance_km", nullable = false)
    private Double distanceKm;

    @Column(name = "base_fare", nullable = false)
    private Double baseFare;

    @Column(name = "rate_per_km", nullable = false)
    private Double ratePerKm;

    @Column(name = "seats_booked", nullable = false)
    private Integer seatsBooked = 1;

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt;

    public Fare() {
    }

    public Fare(RideRequest request, Ride ride, User passenger,
                Double distanceKm, Double baseFare, Double ratePerKm,
                Integer seatsBooked, Double totalAmount) {
        this.request = request;
        this.ride = ride;
        this.passenger = passenger;
        this.distanceKm = distanceKm;
        this.baseFare = baseFare;
        this.ratePerKm = ratePerKm;
        this.seatsBooked = seatsBooked != null ? seatsBooked : 1;
        this.totalAmount = totalAmount;
        this.paymentStatus = PaymentStatus.PENDING;
        this.calculatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RideRequest getRequest() {
        return request;
    }

    public void setRequest(RideRequest request) {
        this.request = request;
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

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public Double getBaseFare() {
        return baseFare;
    }

    public void setBaseFare(Double baseFare) {
        this.baseFare = baseFare;
    }

    public Double getRatePerKm() {
        return ratePerKm;
    }

    public void setRatePerKm(Double ratePerKm) {
        this.ratePerKm = ratePerKm;
    }

    public Integer getSeatsBooked() {
        return seatsBooked;
    }

    public void setSeatsBooked(Integer seatsBooked) {
        this.seatsBooked = seatsBooked;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
    }
}


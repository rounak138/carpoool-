package com.carpool.fare.dto;

/**
 * Response DTO for fare estimates (before booking) and confirmed fares.
 */
public class FareResponse {

    private Long fareId;
    private Long requestId;
    private Long rideId;
    private Long passengerId;
    private String passengerName;
    private Double distanceKm;
    private Double baseFare;
    private Double ratePerKm;
    private Integer seatsBooked;
    private Double totalAmount;
    private String paymentStatus;
    private String calculatedAt;
    private String breakdown;

    public FareResponse() {
    }

    // Full constructor for confirmed fares
    public FareResponse(Long fareId, Long requestId, Long rideId,
                        Long passengerId, String passengerName,
                        Double distanceKm, Double baseFare, Double ratePerKm,
                        Integer seatsBooked, Double totalAmount,
                        String paymentStatus, String calculatedAt, String breakdown) {
        this.fareId = fareId;
        this.requestId = requestId;
        this.rideId = rideId;
        this.passengerId = passengerId;
        this.passengerName = passengerName;
        this.distanceKm = distanceKm;
        this.baseFare = baseFare;
        this.ratePerKm = ratePerKm;
        this.seatsBooked = seatsBooked;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
        this.calculatedAt = calculatedAt;
        this.breakdown = breakdown;
    }

    // Lightweight constructor for pre-booking estimates (no fareId yet)
    public FareResponse(Double distanceKm, Double baseFare, Double ratePerKm,
                        Integer seatsBooked, Double totalAmount, String breakdown) {
        this.distanceKm = distanceKm;
        this.baseFare = baseFare;
        this.ratePerKm = ratePerKm;
        this.seatsBooked = seatsBooked;
        this.totalAmount = totalAmount;
        this.breakdown = breakdown;
    }

    // Getters and Setters
    public Long getFareId() { return fareId; }
    public void setFareId(Long fareId) { this.fareId = fareId; }

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public Long getRideId() { return rideId; }
    public void setRideId(Long rideId) { this.rideId = rideId; }

    public Long getPassengerId() { return passengerId; }
    public void setPassengerId(Long passengerId) { this.passengerId = passengerId; }

    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }

    public Double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Double distanceKm) { this.distanceKm = distanceKm; }

    public Double getBaseFare() { return baseFare; }
    public void setBaseFare(Double baseFare) { this.baseFare = baseFare; }

    public Double getRatePerKm() { return ratePerKm; }
    public void setRatePerKm(Double ratePerKm) { this.ratePerKm = ratePerKm; }

    public Integer getSeatsBooked() { return seatsBooked; }
    public void setSeatsBooked(Integer seatsBooked) { this.seatsBooked = seatsBooked; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(String calculatedAt) { this.calculatedAt = calculatedAt; }

    public String getBreakdown() { return breakdown; }
    public void setBreakdown(String breakdown) { this.breakdown = breakdown; }
}


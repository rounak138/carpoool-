package com.carpool.matching.dto;

import com.carpool.ride.dto.RideResponse;

/**
 * Match result representing a suitable driver ride and its ranking metrics.
 */
public class MatchResult {

    private RideResponse ride;
    private double pickupDistanceKm;
    private double dropDistanceKm;
    private double estimatedDetourKm;
    private long timeDifferenceMinutes;
    private double matchScore;
    private String matchReason;

    public MatchResult() {
    }

    public MatchResult(RideResponse ride, double pickupDistanceKm, double dropDistanceKm,
                       double estimatedDetourKm, long timeDifferenceMinutes,
                       double matchScore, String matchReason) {
        this.ride = ride;
        this.pickupDistanceKm = Math.round(pickupDistanceKm * 100.0) / 100.0;
        this.dropDistanceKm = Math.round(dropDistanceKm * 100.0) / 100.0;
        this.estimatedDetourKm = Math.round(estimatedDetourKm * 100.0) / 100.0;
        this.timeDifferenceMinutes = timeDifferenceMinutes;
        this.matchScore = matchScore;
        this.matchReason = matchReason;
    }

    public RideResponse getRide() {
        return ride;
    }

    public void setRide(RideResponse ride) {
        this.ride = ride;
    }

    public double getPickupDistanceKm() {
        return pickupDistanceKm;
    }

    public void setPickupDistanceKm(double pickupDistanceKm) {
        this.pickupDistanceKm = pickupDistanceKm;
    }

    public double getDropDistanceKm() {
        return dropDistanceKm;
    }

    public void setDropDistanceKm(double dropDistanceKm) {
        this.dropDistanceKm = dropDistanceKm;
    }

    public double getEstimatedDetourKm() {
        return estimatedDetourKm;
    }

    public void setEstimatedDetourKm(double estimatedDetourKm) {
        this.estimatedDetourKm = estimatedDetourKm;
    }

    public long getTimeDifferenceMinutes() {
        return timeDifferenceMinutes;
    }

    public void setTimeDifferenceMinutes(long timeDifferenceMinutes) {
        this.timeDifferenceMinutes = timeDifferenceMinutes;
    }

    public double getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(double matchScore) {
        this.matchScore = matchScore;
    }

    public String getMatchReason() {
        return matchReason;
    }

    public void setMatchReason(String matchReason) {
        this.matchReason = matchReason;
    }
}


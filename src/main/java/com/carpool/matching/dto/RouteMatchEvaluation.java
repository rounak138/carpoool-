package com.carpool.matching.dto;

/**
 * Result of evaluating a driver's route against a passenger's pickup and drop coordinates.
 */
public record RouteMatchEvaluation(
        boolean isMatch,
        double pickupDistanceKm,
        double dropDistanceKm,
        double estimatedDetourKm,
        String rejectionReason
) {
    public static RouteMatchEvaluation match(double pickupDist, double dropDist, double detour) {
        return new RouteMatchEvaluation(true, pickupDist, dropDist, detour, null);
    }

    public static RouteMatchEvaluation reject(String reason, double pickupDist, double dropDist) {
        return new RouteMatchEvaluation(false, pickupDist, dropDist, 0.0, reason);
    }
}


package com.carpool.fare.service;

import com.carpool.matching.service.DistanceCalculator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Calculates passenger fare based on distance and configurable rates.
 *
 * Formula:
 *   distanceKm = Haversine(pickup, drop) in km
 *   baseFare   = configurable fixed charge (e.g. ₹20)
 *   costPerKm  = configurable rate per km (e.g. ₹8/km)
 *   totalFare  = round( baseFare + costPerKm * distanceKm, 2 )
 *
 * Design note:
 *   We use the passenger's actual pickup-to-drop distance,
 *   NOT the full driver route length. This ensures the passenger
 *   only pays for the portion of the journey they consume.
 */
@Component
public class FareCalculator {

    private final DistanceCalculator distanceCalculator;

    @Value("${carpool.fare.base-fare:20.0}")
    private double baseFare;

    @Value("${carpool.fare.rate-per-km:8.0}")
    private double ratePerKm;

    public FareCalculator(DistanceCalculator distanceCalculator) {
        this.distanceCalculator = distanceCalculator;
    }

    /**
     * Calculates the passenger's straight-line pickup-to-drop distance using Haversine.
     */
    public double calculateDistanceKm(double pickupLat, double pickupLon,
                                      double dropLat, double dropLon) {
        return distanceCalculator.calculateDistance(pickupLat, pickupLon, dropLat, dropLon);
    }

    /**
     * Calculates total fare for a given distance and number of seats.
     * The base fare is shared across all seats; the per-km charge scales with seats.
     *
     * Example: Pickup → Drop = 12 km, 1 seat:
     *   = 20.0 + (8.0 × 12.0) = ₹116.00
     *
     * Example: Same trip, 2 seats:
     *   = 20.0 + (8.0 × 12.0 × 2) = ₹212.00
     */
    public double calculateTotalFare(double distanceKm, int seats) {
        double raw = baseFare + (ratePerKm * distanceKm * seats);
        return Math.round(raw * 100.0) / 100.0;
    }

    /**
     * Estimates fare when only the driver's full route coordinates are known,
     * not the specific pickup and drop coords.
     * Uses the full route Haversine distance as a proxy.
     */
    public double estimateFareFromDriverRoute(double driverStartLat, double driverStartLon,
                                              double driverEndLat, double driverEndLon,
                                              int seats) {
        double distanceKm = distanceCalculator.calculateDistance(
                driverStartLat, driverStartLon, driverEndLat, driverEndLon
        );
        return calculateTotalFare(distanceKm, seats);
    }

    // Exposed for testing and response DTOs
    public double getBaseFare() {
        return baseFare;
    }

    public double getRatePerKm() {
        return ratePerKm;
    }
}


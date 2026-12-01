package com.carpool.matching.service;

import com.carpool.matching.dto.GeoPoint;
import com.carpool.matching.dto.RouteMatchEvaluation;
import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RoutePoint;
import com.carpool.user.entity.Role;
import com.carpool.user.entity.User;
import com.carpool.vehicle.entity.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RouteMatchingServiceTest {

    private DistanceCalculator distanceCalculator;
    private RouteMatchingService routeMatchingService;

    @BeforeEach
    void setUp() {
        distanceCalculator = new DistanceCalculator();
        routeMatchingService = new RouteMatchingService(distanceCalculator, 3.0, 3.0);
    }

    @Test
    @DisplayName("Practical Test: Driver Rohan (Raj Nagar -> Mayur Vihar) matches Passenger Amit along route")
    void evaluateRoute_RohanAndAmit_MatchesSuccessfully() {
        User rohan = new User("rohan@example.com", "hash", "Rohan Driver", "999", Role.DRIVER);
        rohan.setId(1L);
        Vehicle vehicle = new Vehicle(rohan, "DL01AB1234", "Honda City", 4, "White");

        // Driver Rohan: Starts Raj Nagar (28.6942, 77.4378), Ends Mayur Vihar (28.6083, 77.2954)
        Ride rohanRide = new Ride(
                rohan, vehicle,
                "Raj Nagar Extension", 28.6942, 77.4378,
                "Mayur Vihar Phase 1", 28.6083, 77.2954,
                LocalDateTime.now().plusDays(1).withHour(6).withMinute(0),
                3
        );
        rohanRide.setId(100L);

        // Add intermediate waypoint: Anand Vihar (28.6469, 77.3160)
        rohanRide.addWaypoint(new RoutePoint(1, "Anand Vihar ISBT", 28.6469, 77.3160));

        // Passenger Amit: Pickup near Raj Nagar (28.6850, 77.4250), Drop at Mayur Vihar (28.6050, 77.2980)
        GeoPoint amitPickup = GeoPoint.of(28.6850, 77.4250);
        GeoPoint amitDrop = GeoPoint.of(28.6050, 77.2980);

        RouteMatchEvaluation eval = routeMatchingService.evaluateRoute(rohanRide, amitPickup, amitDrop, 3.0, 3.0);

        assertTrue(eval.isMatch(), "Rohan's route should match Amit's commute");
        assertTrue(eval.pickupDistanceKm() < 2.0, "Pickup should be within 2 km of route");
        assertTrue(eval.dropDistanceKm() < 1.0, "Drop should be within 1 km of destination");
        assertTrue(eval.estimatedDetourKm() >= 0.0, "Detour should be non-negative");
    }

    @Test
    @DisplayName("evaluateRoute should reject passenger traveling in opposite direction")
    void evaluateRoute_ReverseDirection_Rejects() {
        User rohan = new User("rohan@example.com", "hash", "Rohan Driver", "999", Role.DRIVER);
        Vehicle vehicle = new Vehicle(rohan, "DL01AB1234", "Honda City", 4, "White");

        // Rohan travels East to West: (28.0, 77.0) -> (28.0, 77.4)
        Ride ride = new Ride(rohan, vehicle, "A", 28.0, 77.0, "B", 28.0, 77.4,
                LocalDateTime.now().plusDays(1), 3);

        // Passenger wants to travel West to East (opposite direction!): Pickup at 77.3, Drop at 77.1
        GeoPoint pickup = GeoPoint.of(28.001, 77.3);
        GeoPoint drop = GeoPoint.of(28.001, 77.1);

        RouteMatchEvaluation eval = routeMatchingService.evaluateRoute(ride, pickup, drop, 3.0, 3.0);

        assertFalse(eval.isMatch());
        assertNotNull(eval.rejectionReason());
        assertTrue(eval.rejectionReason().contains("Direction mismatch"));
    }

    @Test
    @DisplayName("evaluateRoute should reject passenger when pickup point is too far from route")
    void evaluateRoute_PickupTooFar_Rejects() {
        User rohan = new User("rohan@example.com", "hash", "Rohan Driver", "999", Role.DRIVER);
        Vehicle vehicle = new Vehicle(rohan, "DL01AB1234", "Honda City", 4, "White");

        Ride ride = new Ride(rohan, vehicle, "A", 28.0, 77.0, "B", 28.0, 77.4,
                LocalDateTime.now().plusDays(1), 3);

        // Pickup is 20 km North
        GeoPoint farPickup = GeoPoint.of(28.2, 77.2);
        GeoPoint validDrop = GeoPoint.of(28.001, 77.3);

        RouteMatchEvaluation eval = routeMatchingService.evaluateRoute(ride, farPickup, validDrop, 3.0, 3.0);

        assertFalse(eval.isMatch());
        assertTrue(eval.rejectionReason().contains("Pickup distance"));
    }
}


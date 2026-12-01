package com.carpool.matching.service;

import com.carpool.matching.dto.GeoPoint;
import com.carpool.matching.dto.MatchQueryRequest;
import com.carpool.matching.dto.MatchResult;
import com.carpool.matching.dto.RouteMatchEvaluation;
import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RideStatus;
import com.carpool.ride.repository.RideRepository;
import com.carpool.user.entity.Role;
import com.carpool.user.entity.User;
import com.carpool.vehicle.entity.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class MatchingServiceTest {

    private RideRepository rideRepository;
    private RouteMatchingService routeMatchingService;
    private MatchScorer matchScorer;
    private MatchingService matchingService;

    @BeforeEach
    void setUp() {
        rideRepository = Mockito.mock(RideRepository.class);
        routeMatchingService = Mockito.mock(RouteMatchingService.class);
        matchScorer = Mockito.mock(MatchScorer.class);
        matchingService = new MatchingService(rideRepository, routeMatchingService, matchScorer);
    }

    @Test
    @DisplayName("findMatchingRides should query candidates, evaluate routes, and return sorted by score descending")
    void findMatchingRides_RanksCorrectly() {
        LocalDateTime requestTime = LocalDateTime.of(2026, 11, 15, 6, 0);

        MatchQueryRequest request = new MatchQueryRequest(
                "Raj Nagar", 28.6942, 77.4378,
                "Mayur Vihar", 28.6083, 77.2954,
                requestTime, 60, 1, 5.0
        );

        User driver1 = new User("driver1@example.com", "h", "Driver One", "111", Role.DRIVER);
        driver1.setId(1L);
        driver1.setAverageRating(4.9);
        Vehicle v1 = new Vehicle(driver1, "DL01", "City", 4, "White");
        Ride ride1 = new Ride(driver1, v1, "A", 28.69, 77.43, "B", 28.60, 77.29, requestTime.plusMinutes(5), 3);
        ride1.setId(101L);

        User driver2 = new User("driver2@example.com", "h", "Driver Two", "222", Role.DRIVER);
        driver2.setId(2L);
        driver2.setAverageRating(4.2);
        Vehicle v2 = new Vehicle(driver2, "DL02", "Swift", 4, "Red");
        Ride ride2 = new Ride(driver2, v2, "A", 28.69, 77.43, "B", 28.60, 77.29, requestTime.plusMinutes(25), 2);
        ride2.setId(102L);

        when(rideRepository.findActiveRidesInTimeWindow(any(), any(), eq(1), eq(RideStatus.SCHEDULED)))
                .thenReturn(List.of(ride1, ride2));

        // Ride 1 is a close match (detour 1.2 km)
        when(routeMatchingService.evaluateRoute(eq(ride1), any(GeoPoint.class), any(GeoPoint.class), any(), any()))
                .thenReturn(RouteMatchEvaluation.match(0.5, 0.4, 1.2));
        when(matchScorer.calculateScore(eq(1.2), eq(5L), eq(4.9))).thenReturn(92.5);

        // Ride 2 is a looser match (detour 3.8 km)
        when(routeMatchingService.evaluateRoute(eq(ride2), any(GeoPoint.class), any(GeoPoint.class), any(), any()))
                .thenReturn(RouteMatchEvaluation.match(1.5, 1.2, 3.8));
        when(matchScorer.calculateScore(eq(3.8), eq(25L), eq(4.2))).thenReturn(71.0);

        List<MatchResult> results = matchingService.findMatchingRides(request);

        assertNotNull(results);
        assertEquals(2, results.size());

        // Verifies highest score is ranked first
        assertEquals(101L, results.get(0).getRide().getId());
        assertEquals(92.5, results.get(0).getMatchScore());

        assertEquals(102L, results.get(1).getRide().getId());
        assertEquals(71.0, results.get(1).getMatchScore());
        assertTrue(results.get(0).getMatchScore() > results.get(1).getMatchScore());
    }

    @Test
    @DisplayName("findMatchingRides should filter out non-matching routes")
    void findMatchingRides_FiltersNonMatches() {
        LocalDateTime requestTime = LocalDateTime.of(2026, 11, 15, 6, 0);

        MatchQueryRequest request = new MatchQueryRequest(
                "Raj Nagar", 28.6942, 77.4378,
                "Mayur Vihar", 28.6083, 77.2954,
                requestTime, 60, 1, 5.0
        );

        User driver = new User("driver@example.com", "h", "Driver", "111", Role.DRIVER);
        driver.setId(1L);
        Vehicle v = new Vehicle(driver, "DL01", "City", 4, "White");
        Ride ride = new Ride(driver, v, "A", 28.69, 77.43, "B", 28.60, 77.29, requestTime, 3);
        ride.setId(101L);

        when(rideRepository.findActiveRidesInTimeWindow(any(), any(), eq(1), eq(RideStatus.SCHEDULED)))
                .thenReturn(List.of(ride));

        // Evaluate returns false (e.g. pickup too far)
        when(routeMatchingService.evaluateRoute(eq(ride), any(GeoPoint.class), any(GeoPoint.class), any(), any()))
                .thenReturn(RouteMatchEvaluation.reject("Pickup too far", 10.0, 0.0));

        List<MatchResult> results = matchingService.findMatchingRides(request);

        assertTrue(results.isEmpty(), "Non-matching candidate should be filtered out");
    }
}


package com.carpool.matching.service;

import com.carpool.matching.dto.GeoPoint;
import com.carpool.matching.dto.MatchQueryRequest;
import com.carpool.matching.dto.MatchResult;
import com.carpool.matching.dto.RouteMatchEvaluation;
import com.carpool.ride.dto.RideResponse;
import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RideStatus;
import com.carpool.ride.repository.RideRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * High-performance carpool matching coordinator that finds, evaluates,
 * scores, and ranks candidate driver routes for a passenger request.
 */
@Service
public class MatchingService {

    private final RideRepository rideRepository;
    private final RouteMatchingService routeMatchingService;
    private final MatchScorer matchScorer;

    public MatchingService(RideRepository rideRepository,
                           RouteMatchingService routeMatchingService,
                           MatchScorer matchScorer) {
        this.rideRepository = rideRepository;
        this.routeMatchingService = routeMatchingService;
        this.matchScorer = matchScorer;
    }

    /**
     * Executes the carpool route matching engine and returns ranked candidates.
     */
    @Transactional(readOnly = true)
    public List<MatchResult> findMatchingRides(MatchQueryRequest request) {
        int windowMinutes = request.getTimeWindowMinutes() != null ? request.getTimeWindowMinutes() : 60;
        int seatsNeeded = request.getSeatsNeeded() != null ? request.getSeatsNeeded() : 1;

        LocalDateTime fromTime = request.getPreferredDepartureTime().minusMinutes(windowMinutes);
        LocalDateTime toTime = request.getPreferredDepartureTime().plusMinutes(windowMinutes);

        // Fetch candidate scheduled rides within the temporal window with sufficient seats
        List<Ride> candidates = rideRepository.findActiveRidesInTimeWindow(
                fromTime, toTime, seatsNeeded, RideStatus.SCHEDULED);

        GeoPoint pickup = GeoPoint.of(request.getPickupLatitude(), request.getPickupLongitude());
        GeoPoint drop = GeoPoint.of(request.getDropLatitude(), request.getDropLongitude());

        List<MatchResult> matches = new ArrayList<>();

        for (Ride ride : candidates) {
            // Spatial & directional route evaluation
            RouteMatchEvaluation eval = routeMatchingService.evaluateRoute(
                    ride, pickup, drop, null, null);

            if (!eval.isMatch()) {
                continue;
            }

            // Optional max detour constraint check
            if (request.getMaxDetourKm() != null && eval.estimatedDetourKm() > request.getMaxDetourKm()) {
                continue;
            }

            long timeDiffMinutes = Math.abs(Duration.between(
                    request.getPreferredDepartureTime(),
                    ride.getDepartureTime()
            ).toMinutes());

            double score = matchScorer.calculateScore(
                    eval.estimatedDetourKm(),
                    timeDiffMinutes,
                    ride.getDriver().getAverageRating()
            );

            String reason = String.format("Pickup %.2f km from route, drop %.2f km from route, detour %.2f km, ±%d min",
                    eval.pickupDistanceKm(), eval.dropDistanceKm(), eval.estimatedDetourKm(), timeDiffMinutes);

            matches.add(new MatchResult(
                    RideResponse.fromEntity(ride),
                    eval.pickupDistanceKm(),
                    eval.dropDistanceKm(),
                    eval.estimatedDetourKm(),
                    timeDiffMinutes,
                    score,
                    reason
            ));
        }

        // Rank drivers: highest score first
        matches.sort(Comparator.comparingDouble(MatchResult::getMatchScore).reversed());

        return matches;
    }
}


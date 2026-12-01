package com.carpool.matching.service;

import com.carpool.matching.dto.GeoPoint;
import com.carpool.matching.dto.RouteMatchEvaluation;
import com.carpool.matching.dto.RouteProjection;
import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RoutePoint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service evaluating route spatial suitability, directional validity,
 * and true detour estimates for carpool matching.
 */
@Service
public class RouteMatchingService {

    private final DistanceCalculator distanceCalculator;
    private final double defaultMaxPickupDistanceKm;
    private final double defaultMaxDropDistanceKm;

    public RouteMatchingService(
            DistanceCalculator distanceCalculator,
            @Value("${app.matching.max-pickup-distance-km:3.0}") double maxPickupDistanceKm,
            @Value("${app.matching.max-drop-distance-km:3.0}") double maxDropDistanceKm) {
        this.distanceCalculator = distanceCalculator;
        this.defaultMaxPickupDistanceKm = maxPickupDistanceKm;
        this.defaultMaxDropDistanceKm = maxDropDistanceKm;
    }

    /**
     * Builds an ordered list of geographical points representing the driver's full journey:
     * [Start Point, Waypoint 1, ..., Waypoint N, Destination Point]
     */
    public List<GeoPoint> buildDriverRoute(Ride ride) {
        List<GeoPoint> route = new ArrayList<>();
        route.add(GeoPoint.of(ride.getStartLatitude(), ride.getStartLongitude()));

        if (ride.getWaypoints() != null && !ride.getWaypoints().isEmpty()) {
            for (RoutePoint wp : ride.getWaypoints()) {
                route.add(GeoPoint.of(wp.getLatitude(), wp.getLongitude()));
            }
        }

        route.add(GeoPoint.of(ride.getDestinationLatitude(), ride.getDestinationLongitude()));
        return route;
    }

    /**
     * Evaluates whether a driver's route is suitable for the passenger's pickup and drop points.
     */
    public RouteMatchEvaluation evaluateRoute(Ride ride, GeoPoint pickup, GeoPoint drop,
                                              Double maxPickupThresholdKm, Double maxDropThresholdKm) {
        double pickupThreshold = maxPickupThresholdKm != null ? maxPickupThresholdKm : defaultMaxPickupDistanceKm;
        double dropThreshold = maxDropThresholdKm != null ? maxDropThresholdKm : defaultMaxDropDistanceKm;

        List<GeoPoint> route = buildDriverRoute(ride);

        // Project passenger pickup point onto the driver's route polyline
        RouteProjection pickupProj = distanceCalculator.projectPointOnRoute(pickup, route);
        if (pickupProj.distanceKm() > pickupThreshold) {
            return RouteMatchEvaluation.reject(
                    String.format("Pickup distance (%.2f km) exceeds threshold (%.2f km)",
                            pickupProj.distanceKm(), pickupThreshold),
                    pickupProj.distanceKm(), 0.0);
        }

        // Project passenger drop point onto the driver's route polyline
        RouteProjection dropProj = distanceCalculator.projectPointOnRoute(drop, route);
        if (dropProj.distanceKm() > dropThreshold) {
            return RouteMatchEvaluation.reject(
                    String.format("Drop distance (%.2f km) exceeds threshold (%.2f km)",
                            dropProj.distanceKm(), dropThreshold),
                    pickupProj.distanceKm(), dropProj.distanceKm());
        }

        // Directional validation: Pickup must occur BEFORE drop along the driver's travel direction
        if (pickupProj.routeProgress() >= dropProj.routeProgress()) {
            return RouteMatchEvaluation.reject(
                    "Direction mismatch: Passenger pickup point occurs after or at the same point as drop point along driver route",
                    pickupProj.distanceKm(), dropProj.distanceKm());
        }

        // Calculate true detour distance
        double detourKm = calculateDetourDistance(route, pickup, drop, pickupProj, dropProj);

        return RouteMatchEvaluation.match(pickupProj.distanceKm(), dropProj.distanceKm(), detourKm);
    }

    /**
     * Calculates the additional distance the driver must travel off their ideal path
     * to visit passenger pickup P and passenger drop D.
     */
    public double calculateDetourDistance(List<GeoPoint> route,
                                          GeoPoint pickup,
                                          GeoPoint drop,
                                          RouteProjection pickupProj,
                                          RouteProjection dropProj) {
        int segP = pickupProj.segmentIndex();
        int segD = dropProj.segmentIndex();

        if (segP == segD) {
            // Both pickup and drop lie on the same route segment [A, B]
            GeoPoint a = route.get(segP);
            GeoPoint b = route.get(segP + 1);

            double originalSegDist = distanceCalculator.calculateDistance(a, b);
            double detouredDist = distanceCalculator.calculateDistance(a, pickup)
                                + distanceCalculator.calculateDistance(pickup, drop)
                                + distanceCalculator.calculateDistance(drop, b);

            return Math.max(0.0, detouredDist - originalSegDist);
        } else {
            // Pickup is on segment segP [A_p, B_p], Drop is on segment segD [A_d, B_d] (segP < segD)
            GeoPoint ap = route.get(segP);
            GeoPoint bp = route.get(segP + 1);
            double origSegP = distanceCalculator.calculateDistance(ap, bp);
            double detourP = (distanceCalculator.calculateDistance(ap, pickup)
                            + distanceCalculator.calculateDistance(pickup, bp)) - origSegP;

            GeoPoint ad = route.get(segD);
            GeoPoint bd = route.get(segD + 1);
            double origSegD = distanceCalculator.calculateDistance(ad, bd);
            double detourD = (distanceCalculator.calculateDistance(ad, drop)
                            + distanceCalculator.calculateDistance(drop, bd)) - origSegD;

            return Math.max(0.0, detourP + detourD);
        }
    }
}


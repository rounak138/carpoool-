package com.carpool.matching.dto;

/**
 * Result of projecting a point onto a route polyline.
 *
 * @param distanceKm    Perpendicular / minimum distance from point to the route in kilometers.
 * @param routeProgress Monotonically increasing progress along the route (e.g. segmentIndex + t).
 * @param segmentIndex  Index of the segment on which the closest point lies.
 * @param closestPoint  The coordinates of the projected point on the route.
 */
public record RouteProjection(
        double distanceKm,
        double routeProgress,
        int segmentIndex,
        GeoPoint closestPoint
) {}


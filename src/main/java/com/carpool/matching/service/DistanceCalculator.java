package com.carpool.matching.service;

import com.carpool.matching.dto.GeoPoint;
import com.carpool.matching.dto.RouteProjection;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Pure mathematical geospatial calculator implementing the Haversine formula
 * and point-to-polyline cross-track projections without external APIs.
 */
@Component
public class DistanceCalculator {

    public static final double EARTH_RADIUS_KM = 6371.0088;

    /**
     * Calculates the great-circle distance between two points on Earth using the Haversine formula.
     *
     * @return Distance in kilometers.
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);

        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0) +
                   Math.cos(phi1) * Math.cos(phi2) *
                   Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);

        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));

        return EARTH_RADIUS_KM * c;
    }

    public double calculateDistance(GeoPoint p1, GeoPoint p2) {
        return calculateDistance(p1.latitude(), p1.longitude(), p2.latitude(), p2.longitude());
    }

    /**
     * Calculates the total straight-line length of an ordered polyline in kilometers.
     */
    public double calculatePolylineLength(List<GeoPoint> polyline) {
        if (polyline == null || polyline.size() < 2) {
            return 0.0;
        }
        double total = 0.0;
        for (int i = 0; i < polyline.size() - 1; i++) {
            total += calculateDistance(polyline.get(i), polyline.get(i + 1));
        }
        return total;
    }

    /**
     * Finds the minimum distance from point P to line segment [A, B] and computes
     * the projected closest point and parameter t in [0, 1].
     */
    public RouteProjection projectPointOnSegment(GeoPoint p, GeoPoint a, GeoPoint b, int segmentIndex) {
        double segLength = calculateDistance(a, b);
        if (segLength < 1e-6) {
            double dist = calculateDistance(p, a);
            return new RouteProjection(dist, segmentIndex, segmentIndex, a);
        }

        // Local equirectangular planar projection centered at point A
        double meanLatRad = Math.toRadians((a.latitude() + p.latitude()) / 2.0);
        double degToKmLat = (Math.PI * EARTH_RADIUS_KM) / 180.0;
        double degToKmLon = degToKmLat * Math.cos(meanLatRad);

        double ax = 0.0;
        double ay = 0.0;

        double bx = (b.longitude() - a.longitude()) * degToKmLon;
        double by = (b.latitude() - a.latitude()) * degToKmLat;

        double px = (p.longitude() - a.longitude()) * degToKmLon;
        double py = (p.latitude() - a.latitude()) * degToKmLat;

        double vx = bx - ax;
        double vy = by - ay;
        double segLenSq = vx * vx + vy * vy;

        // Parameter t = (P - A) . (B - A) / |B - A|^2
        double t = ((px - ax) * vx + (py - ay) * vy) / segLenSq;

        // Clamp t to segment bounds [0, 1]
        double clampedT = Math.max(0.0, Math.min(1.0, t));

        // Compute coordinates of the closest point
        double closestLat = a.latitude() + clampedT * (b.latitude() - a.latitude());
        double closestLon = a.longitude() + clampedT * (b.longitude() - a.longitude());
        GeoPoint closestPoint = GeoPoint.of(closestLat, closestLon);

        double distKm = calculateDistance(p, closestPoint);
        double progress = segmentIndex + clampedT;

        return new RouteProjection(distKm, progress, segmentIndex, closestPoint);
    }

    /**
     * Projects a point onto a polyline/sequence of coordinates,
     * returning the global minimum distance and route progress.
     */
    public RouteProjection projectPointOnRoute(GeoPoint point, List<GeoPoint> route) {
        if (route == null || route.isEmpty()) {
            throw new IllegalArgumentException("Route must contain at least one point");
        }

        if (route.size() == 1) {
            double dist = calculateDistance(point, route.get(0));
            return new RouteProjection(dist, 0.0, 0, route.get(0));
        }

        RouteProjection bestProjection = null;

        for (int i = 0; i < route.size() - 1; i++) {
            GeoPoint a = route.get(i);
            GeoPoint b = route.get(i + 1);

            RouteProjection proj = projectPointOnSegment(point, a, b, i);
            if (bestProjection == null || proj.distanceKm() < bestProjection.distanceKm()) {
                bestProjection = proj;
            }
        }

        return bestProjection;
    }
}


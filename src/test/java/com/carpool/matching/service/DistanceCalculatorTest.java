package com.carpool.matching.service;

import com.carpool.matching.dto.GeoPoint;
import com.carpool.matching.dto.RouteProjection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DistanceCalculatorTest {

    private DistanceCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new DistanceCalculator();
    }

    @Test
    @DisplayName("Haversine formula should accurately compute straight-line distance between two coordinates")
    void calculateDistance_Accurate() {
        // Connaught Place, New Delhi (28.6315, 77.2167) to India Gate, New Delhi (28.6129, 77.2295)
        // Straight line distance is approximately 2.4 km
        double distance = calculator.calculateDistance(28.6315, 77.2167, 28.6129, 77.2295);

        assertTrue(distance > 2.0 && distance < 2.8, "Distance should be approx 2.4 km, got: " + distance);
    }

    @Test
    @DisplayName("projectPointOnSegment should compute perpendicular projection onto segment")
    void projectPointOnSegment_Perpendicular() {
        // Segment from A(28.0, 77.0) to B(28.0, 77.2) - directly East-West line
        GeoPoint a = GeoPoint.of(28.0, 77.0);
        GeoPoint b = GeoPoint.of(28.0, 77.2);

        // Point P is at (28.01, 77.1) - slightly North of midpoint
        GeoPoint p = GeoPoint.of(28.01, 77.1);

        RouteProjection proj = calculator.projectPointOnSegment(p, a, b, 0);

        // Projected point should be at midpoint latitude ~28.0 and longitude ~77.1
        assertEquals(0.5, proj.routeProgress(), 0.05, "Progress should be around 0.5 (midpoint)");
        assertTrue(proj.distanceKm() > 1.0 && proj.distanceKm() < 1.3,
                "Distance should be approx 1.11 km North, got: " + proj.distanceKm());
    }

    @Test
    @DisplayName("projectPointOnSegment should clamp to endpoint A when point is behind segment origin")
    void projectPointOnSegment_ClampsToA() {
        GeoPoint a = GeoPoint.of(28.0, 77.0);
        GeoPoint b = GeoPoint.of(28.0, 77.2);
        GeoPoint p = GeoPoint.of(28.0, 76.8); // West of A

        RouteProjection proj = calculator.projectPointOnSegment(p, a, b, 0);

        assertEquals(0.0, proj.routeProgress(), 1e-4);
        assertEquals(a.latitude(), proj.closestPoint().latitude(), 1e-4);
        assertEquals(a.longitude(), proj.closestPoint().longitude(), 1e-4);
    }

    @Test
    @DisplayName("projectPointOnRoute should find closest segment along multi-segment polyline")
    void projectPointOnRoute_MultiSegment() {
        // Route: A -> B -> C
        GeoPoint a = GeoPoint.of(28.0, 77.0);
        GeoPoint b = GeoPoint.of(28.0, 77.2);
        GeoPoint c = GeoPoint.of(28.2, 77.2);
        List<GeoPoint> route = List.of(a, b, c);

        // Point near segment 1 [B, C]
        GeoPoint p = GeoPoint.of(28.1, 77.21);

        RouteProjection proj = calculator.projectPointOnRoute(p, route);

        assertEquals(1, proj.segmentIndex());
        assertTrue(proj.routeProgress() > 1.0 && proj.routeProgress() < 2.0);
        assertTrue(proj.distanceKm() < 1.5);
    }
}


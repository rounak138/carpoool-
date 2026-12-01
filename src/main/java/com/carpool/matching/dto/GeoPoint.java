package com.carpool.matching.dto;

/**
 * Lightweight immutable representation of a geographic coordinate pair.
 */
public record GeoPoint(double latitude, double longitude) {

    public static GeoPoint of(double latitude, double longitude) {
        return new GeoPoint(latitude, longitude);
    }
}


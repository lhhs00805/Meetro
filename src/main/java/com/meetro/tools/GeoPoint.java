package com.meetro.tools;

/**
 * A point on the map (WGS84 latitude and longitude).
 */
public record GeoPoint(double lat, double lng) {

    /** Mean radius of the Earth in meters. */
    static final double EARTH_RADIUS_M = 6_371_000;

    /**
     * Distance to another point in meters, along the surface of the Earth
     * (haversine formula). Good enough for distances inside a city.
     */
    public double distanceTo(GeoPoint other) {
        double lat1 = Math.toRadians(lat);
        double lat2 = Math.toRadians(other.lat);
        double dLat = lat2 - lat1;
        double dLng = Math.toRadians(other.lng - lng);
        double h = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dLng / 2), 2);
        return 2 * EARTH_RADIUS_M * Math.asin(Math.sqrt(h));
    }
}

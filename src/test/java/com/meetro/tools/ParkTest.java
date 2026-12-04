package com.meetro.tools;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParkTest {

    /** Meters per degree of latitude with our Earth radius. */
    static final double M_PER_DEG = 2 * Math.PI * GeoPoint.EARTH_RADIUS_M / 360;

    /** A point the given number of meters north of {@code p}. */
    static GeoPoint north(GeoPoint p, double meters) {
        return new GeoPoint(p.lat() + meters / M_PER_DEG, p.lng());
    }

    private static final GeoPoint STATION = new GeoPoint(37.5, 127.0);

    @Test
    void circleRadiusComesFromArea() {
        // area of a circle with radius 100m = 31,415.9㎡
        Park park = Park.circle("Test", STATION, Math.PI * 100 * 100);
        assertEquals(100, park.radius(), 0.001);
    }

    @Test
    void edgeDistanceIsCenterDistanceMinusRadius() {
        Park park = Park.circle("Test", north(STATION, 800), Math.PI * 100 * 100);
        assertEquals(700, park.edgeDistanceFrom(STATION), 0.01);
    }

    @Test
    void edgeDistanceIsNegativeInsideThePark() {
        Park park = Park.circle("Test", north(STATION, 50), Math.PI * 100 * 100);
        assertTrue(park.edgeDistanceFrom(STATION) < 0);
    }

    /** A point the given number of meters east of {@code p}. */
    static GeoPoint east(GeoPoint p, double meters) {
        return new GeoPoint(p.lat(), p.lng() + meters / (M_PER_DEG * Math.cos(Math.toRadians(p.lat()))));
    }

    @Test
    void pathEndIsTheNearestPart() {
        Park trail = Park.path("Trail", List.of(
                north(STATION, 2000), north(STATION, 1300), north(STATION, 600)));
        assertEquals(0, trail.radius());
        assertEquals(600, trail.edgeDistanceFrom(STATION), 0.5);
    }

    @Test
    void stationBesideTheMiddleOfALongLineIsNear() {
        // The two points are 1km west and 1km east, 600m north of the station.
        // Both points are about 1,166m away, but the line between them is 600m away.
        GeoPoint north600 = north(STATION, 600);
        Park trail = Park.path("Trail", List.of(east(north600, -1000), east(north600, 1000)));
        assertEquals(600, trail.edgeDistanceFrom(STATION), 0.5);
    }

    @Test
    void parkWithoutPointsIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Park.path("Empty", List.of()));
    }
}

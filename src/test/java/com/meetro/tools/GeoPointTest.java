package com.meetro.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeoPointTest {

    @Test
    void samePointIsZeroMetersAway() {
        GeoPoint p = new GeoPoint(37.5, 127.0);
        assertEquals(0, p.distanceTo(p), 0.001);
    }

    @Test
    void oneThousandthOfADegreeNorthIsAbout111Meters() {
        // 2 * pi * 6,371,000 / 360 / 1000 = 111.19m
        GeoPoint a = new GeoPoint(37.5, 127.0);
        GeoPoint b = new GeoPoint(37.501, 127.0);
        assertEquals(111.19, a.distanceTo(b), 0.01);
    }

    @Test
    void distanceIsTheSameBothWaysAndFitsTwoNextStations() {
        // Gangnam and Yeoksam (line2.json) are next to each other, about 0.8km apart.
        GeoPoint gangnam = new GeoPoint(37.49799, 127.027912);
        GeoPoint yeoksam = new GeoPoint(37.500622, 127.036456);
        assertEquals(gangnam.distanceTo(yeoksam), yeoksam.distanceTo(gangnam), 0.001);
        assertEquals(800, gangnam.distanceTo(yeoksam), 50);
    }
}

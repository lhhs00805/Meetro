package com.meetro.tools;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.meetro.tools.ParkTest.north;
import static org.junit.jupiter.api.Assertions.*;

class WalkCounterTest {

    private static final GeoPoint STATION = new GeoPoint(37.5, 127.0);
    private static final double R100 = Math.PI * 100 * 100;   // area of a 100m-radius circle

    private static WalkResult count(List<Park> parks, List<GeoPoint> entrances) {
        return new WalkCounter(parks, entrances).count(STATION);
    }

    @Test
    void parkWhoseEdgeIsJustInsideCounts() {
        // center 799m away, radius 100m -> edge 699m away
        WalkResult result = count(List.of(Park.circle("A", north(STATION, 799), R100)), List.of());
        assertEquals(List.of("A"), result.bigParks());
    }

    @Test
    void parkWhoseEdgeIsJustOutsideDoesNotCount() {
        // center 801m away, radius 100m -> edge 701m away
        WalkResult result = count(List.of(Park.circle("A", north(STATION, 801), R100)), List.of());
        assertEquals(List.of(), result.bigParks());
    }

    @Test
    void bigParkFartherThan700mFromCenterCanStillCount() {
        // the center is 1,000m away, but a 400m-radius park reaches to 600m
        Park big = Park.circle("Big", north(STATION, 1000), Math.PI * 400 * 400);
        assertEquals(1, count(List.of(big), List.of()).bigParks().size());
    }

    @Test
    void trailCountsWhenOnePointIsNear() {
        Park trail = Park.path("숲길", List.of(north(STATION, 3000), north(STATION, 699)));
        assertEquals(List.of("숲길"), count(List.of(trail), List.of()).bigParks());
    }

    @Test
    void sameParkFromTwoRowsCountsOnce() {
        // the same park in two datasets: "송파나루근린공원(석촌호수)" and "송파나루"
        List<Park> parks = List.of(
                Park.circle("송파나루근린공원(석촌호수)", north(STATION, 300), R100),
                Park.circle("송파나루", north(STATION, 350), R100),
                Park.circle("다른공원", north(STATION, 400), R100));
        assertEquals(List.of("송파나루근린공원(석촌호수)", "다른공원"), count(parks, List.of()).bigParks());
    }

    @Test
    void sameParkKeyRemovesParkWordsAndBrackets() {
        assertEquals("송파나루", WalkCounter.sameParkKey("송파나루근린공원(석촌호수)"));
        assertEquals("불암산", WalkCounter.sameParkKey("불암산<시공원>"));
        assertEquals("불암산", WalkCounter.sameParkKey("불암산도시자연공원"));
        assertEquals("와우", WalkCounter.sameParkKey("와우 근린공원"));
        assertNotEquals(WalkCounter.sameParkKey("서울숲"), WalkCounter.sameParkKey("어린이대공원"));
    }

    @Test
    void hanRiverEntranceWithin700mCounts() {
        assertTrue(count(List.of(), List.of(north(STATION, 699))).hanRiver());
        assertFalse(count(List.of(), List.of(north(STATION, 701))).hanRiver());
    }

    @Test
    void nothingNearby() {
        WalkResult result = count(List.of(), List.of());
        assertEquals(List.of(), result.bigParks());
        assertFalse(result.hanRiver());
    }

    @Test
    void resultHasTheAreaOfEachParkAndZeroForATrail() {
        Park park = Park.circle("A", north(STATION, 300), 250_000);
        Park trail = Park.path("숲길", List.of(north(STATION, 3000), north(STATION, 600)));
        WalkResult result = count(List.of(park, trail), List.of());
        assertEquals(250_000, result.areaOf("A"), 0.01);
        assertEquals(0, result.areaOf("숲길"));
    }

    @Test
    void sameParkFromTwoRowsKeepsTheLargerArea() {
        List<Park> parks = List.of(
                Park.circle("송파나루근린공원(석촌호수)", north(STATION, 300), 100_000),
                Park.circle("송파나루", north(STATION, 350), 280_000));
        assertEquals(280_000, count(parks, List.of()).areaOf("송파나루근린공원(석촌호수)"), 0.01);
    }

    @Test
    void resultNamesTheHanRiverParksWithANearEntrance() {
        WalkCounter counter = WalkCounter.withParkNames(List.of(), List.of(
                new Entrance("뚝섬한강공원", north(STATION, 500)),
                new Entrance("뚝섬한강공원", north(STATION, 600)),
                new Entrance("잠실한강공원", north(STATION, 900))));
        WalkResult result = counter.count(STATION);
        assertTrue(result.hanRiver());
        assertEquals(List.of("뚝섬한강공원"), result.hanRiverParks());
    }
}

package com.meetro.tools;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the real files in data/sources/ and a few stations we checked on a map.
 */
class WalkDataTest {

    private static final Path SOURCES = Path.of("data", "sources");
    private static Map<String, GeoPoint> stations;
    private static WalkCounter counter;

    @BeforeAll
    static void load() throws IOException {
        stations = StationLocations.load(Path.of("data", "lines"));
        counter = new WalkCounter(WalkData.loadParks(SOURCES), WalkData.loadEntrances(SOURCES));
    }

    private static boolean insideSeoul(GeoPoint p) {
        return p.lat() > 37.4 && p.lat() < 37.75 && p.lng() > 126.7 && p.lng() < 127.3;
    }

    @Test
    void everyParkIsBigAndHasASource() throws IOException {
        JsonObject file = WalkData.read(SOURCES.resolve("parks.json"));
        assertFalse(file.get("source").getAsString().isBlank());
        for (JsonElement e : file.getAsJsonArray("parks")) {
            JsonObject park = e.getAsJsonObject();
            assertTrue(park.get("area").getAsDouble() >= 10_000, park + " is smaller than 10,000㎡");
            String from = park.get("from").getAsString();
            assertTrue(from.equals("standard") || from.equals("seoul"), park + " has from " + from);
        }
    }

    @Test
    void everyPointIsInsideSeoul() throws IOException {
        for (Park park : WalkData.loadParks(SOURCES)) {
            if (park.name().equals("서울대공원")) {
                continue;   // a Seoul park in Gwacheon, south of Seoul
            }
            for (GeoPoint p : park.points()) {
                assertTrue(insideSeoul(p), park.name() + " is at " + p);
            }
        }
        for (GeoPoint p : WalkData.loadEntrances(SOURCES)) {
            assertTrue(insideSeoul(p), "Entrance at " + p);
        }
    }

    @Test
    void entrancesAreOpenAndNotCarOnly() throws IOException {
        List<JsonElement> entrances = WalkData.read(SOURCES.resolve("hangang-entrances.json"))
                .getAsJsonArray("entrances").asList();
        // 70 in the source data: 1 under construction and 7 car-only are left out
        assertEquals(62, entrances.size());
        for (JsonElement e : entrances) {
            String name = e.getAsJsonObject().get("name").getAsString();
            assertFalse(name.contains("(차도"), name + " is car-only");
        }
    }

    @Test
    void everyEntranceSaysWhichHanRiverParkItLeadsTo() throws IOException {
        List<Entrance> entrances = WalkData.loadHanRiverEntrances(SOURCES);
        assertEquals(62, entrances.size());
        for (Entrance e : entrances) {
            assertTrue(e.park().endsWith("한강공원"), e.park());
        }
    }

    @Test
    void sebitseomEntranceUsesFixedCoordinates() throws IOException {
        // The source had 37.303031, 126.594236 (degrees and minutes written as a decimal).
        JsonObject sebitseom = WalkData.read(SOURCES.resolve("hangang-entrances.json"))
                .getAsJsonArray("entrances").asList().stream()
                .map(JsonElement::getAsJsonObject)
                .filter(e -> e.get("name").getAsString().contains("세빛섬"))
                .findFirst().orElseThrow();
        assertEquals(37.508419, sebitseom.get("lat").getAsDouble(), 0.000001);
        assertEquals(126.9951, sebitseom.get("lng").getAsDouble(), 0.000001);
    }

    // Stations we checked on a map.

    @Test
    void childrensGrandParkStationHasChildrensGrandPark() {
        assertTrue(counter.count(stations.get("Children's Grand Park")).bigParks().contains("어린이대공원"));
    }

    @Test
    void ttukseomStationHasSeoulForest() {
        assertTrue(counter.count(stations.get("Ttukseom")).bigParks().contains("서울숲"));
    }

    @Test
    void jayangStationIsNextToHanRiverPark() {
        assertTrue(counter.count(stations.get("Jayang")).hanRiver());
    }

    @Test
    void samseongDoesNotGetDapsimniPark() {
        // 답십리근린공원 had a wrong point in Samseong-dong in one dataset (corrections.json).
        assertFalse(counter.count(stations.get("Samseong")).bigParks().stream()
                .anyMatch(name -> name.contains("답십리")));
    }
}

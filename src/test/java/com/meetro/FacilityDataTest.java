package com.meetro;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the real facility files in data/facilities/ against the real line files,
 * like LineDataTest does for the lines. A station name typo would make a station
 * silently disappear from the results, so we catch it here.
 */
class FacilityDataTest {

    private static Set<String> mapStations;
    private static List<Facility> facilities;

    @BeforeAll
    static void readData() throws IOException {
        mapStations = new SubwayGraph(JsonLoader.loadLines(Path.of("data", "lines"))).stations();
        facilities = JsonLoader.loadFacilities(Path.of("data", "facilities"));
        assertFalse(facilities.isEmpty(), "No facility files found");
    }

    @Test
    void everyFacilityStationIsOnTheMap() {
        for (Facility facility : facilities) {
            assertTrue(mapStations.contains(facility.station()),
                    facility.station() + " has a facility file but is not in data/lines");
        }
    }

    @Test
    void everyStationOnTheMapHasExactlyOneFacilityFile() {
        Set<String> seen = new HashSet<>();
        for (Facility facility : facilities) {
            assertTrue(seen.add(facility.station()), facility.station() + " has more than one facility file");
        }
        Set<String> missing = new HashSet<>(mapStations);
        missing.removeAll(seen);
        assertTrue(missing.isEmpty(), "No facility file for " + missing);
    }

    @Test
    void everyFileHasAScoreForEveryPurpose() {
        for (Facility facility : facilities) {
            for (String purpose : InputRules.PURPOSES) {
                assertTrue(facility.scores().containsKey(purpose),
                        facility.station() + " has no score for " + purpose);
            }
        }
    }
}

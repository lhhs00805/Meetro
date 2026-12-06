package com.meetro.tools;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks data/sources/score-rules.json and a few stations with the real data.
 */
class ScoreRulesTest {

    private static final Path SOURCES = Path.of("data", "sources");
    private static ScoreRules rules;
    private static Map<String, GeoPoint> stations;
    private static WalkCounter walk;
    private static MovieCounter movie;

    @BeforeAll
    static void load() throws IOException {
        rules = ScoreRules.load(SOURCES.resolve("score-rules.json"));
        stations = StationLocations.load(Path.of("data", "lines"));
        walk = WalkCounter.withParkNames(WalkData.loadParks(SOURCES), WalkData.loadHanRiverEntrances(SOURCES));
        movie = new MovieCounter(MovieData.loadCinemas(SOURCES));
    }

    private static int walkScore(String station) {
        return rules.walk().score(walk.count(stations.get(station)));
    }

    @Test
    void stopsWhenTheFileIsMissing(@TempDir Path dir) {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> ScoreRules.load(dir.resolve("score-rules.json")));
        assertTrue(e.getMessage().contains("#20"), e.getMessage());
    }

    @Test
    void stopsWhenARuleIsMissing(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("score-rules.json");
        Files.writeString(file, "{ \"movie\": { \"multiplexBrands\": [], \"multiplexPoints\": 3, \"otherPoints\": 1 } }");
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> ScoreRules.load(file));
        assertTrue(e.getMessage().contains("walk"), e.getMessage());
    }

    // Stations with the real data and the rules in score-rules.json.

    @Test
    void childrensGrandParkGetsThreeForAVeryBigPark() {
        assertEquals(3, walkScore("Children's Grand Park"));
    }

    @Test
    void jayangGetsThreeForTheHanRiverPark() {
        assertEquals(3, walkScore("Jayang"));
    }

    @Test
    void sinchonGetsFiveForABigParkATrailAndASmallPark() {
        // 노고산공원 (big) 3 + 경의선숲길 2 + 와우공원 (small) 1 = 6, at most 5
        assertEquals(5, walkScore("Sinchon"));
    }

    @Test
    void hongikUnivGetsFiveForMovie() {
        assertEquals(5, rules.movie().score(movie.count(stations.get("Hongik Univ."))));
    }

    @Test
    void forEveryStationThePointsOfThePlacesGiveTheScore() {
        // The "Why this score" line adds up the points, so it must match the score for all 64 stations.
        for (Map.Entry<String, GeoPoint> station : stations.entrySet()) {
            List<String> cinemas = movie.count(station.getValue());
            int moviePoints = FacilityWriter.moviePlaces(cinemas, rules.movie()).stream()
                    .mapToInt(p -> p.get("points").getAsInt()).sum();
            assertEquals(rules.movie().score(cinemas), Math.min(moviePoints, 5), station.getKey() + " movie");

            WalkResult parks = walk.count(station.getValue());
            int walkPoints = FacilityWriter.walkPlaces(parks, rules.walk()).stream()
                    .mapToInt(p -> p.get("points").getAsInt()).sum();
            assertEquals(rules.walk().score(parks), Math.min(walkPoints, 5), station.getKey() + " walk");
        }
    }
}

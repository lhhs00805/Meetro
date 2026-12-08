package com.meetro.tools;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the real data/sources/cinemas.json and a few places we checked on a map.
 */
class MovieDataTest {

    private static List<Cinema> cinemas;
    private static Map<String, GeoPoint> stations;

    @BeforeAll
    static void load() throws IOException {
        cinemas = MovieData.loadCinemas(Path.of("data", "sources"));
        stations = StationLocations.load(Path.of("data", "lines"));
    }

    private static Cinema find(String name) {
        return cinemas.stream().filter(c -> c.name().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void cinemasAreInsideSeoulAndHaveScreens() {
        assertFalse(cinemas.isEmpty());
        for (Cinema c : cinemas) {
            GeoPoint p = c.location();
            assertTrue(p.lat() > 37.4 && p.lat() < 37.75 && p.lng() > 126.7 && p.lng() < 127.3,
                    c.name() + " is at " + p);
            assertTrue(c.screens() >= 1, c.name() + " has no screens");
        }
    }

    @Test
    void screensAtTheSamePointAreOneCinema() {
        Set<GeoPoint> seen = new HashSet<>();
        for (Cinema c : cinemas) {
            assertTrue(seen.add(c.location()), "Two cinemas at " + c.location());
        }
    }

    @Test
    void epsg5174ConversionMatchesCgvYeouidoOnTheMap() {
        // Picked on Google Maps: GWGG+4C = 37.525312, 126.926063 (a cell of about 14m).
        // With EPSG:5174 the cinema is 77m away; with EPSG:2097 it was 324m away.
        GeoPoint onMap = new GeoPoint(37.525312, 126.926063);
        assertTrue(find("CGV여의도").location().distanceTo(onMap) < 100);
    }

    @Test
    void guuiEastPoleUsesCorrectedPoint() {
        // No coordinates in the source; corrections.json has 37.53667, 127.08781.
        Cinema eastPole = find("메가박스 구의이스트폴");
        assertEquals(37.53667, eastPole.location().lat(), 0.000001);
        assertEquals(127.08781, eastPole.location().lng(), 0.000001);
        assertEquals(8, eastPole.screens());
    }

    @Test
    void recordsThatAreNotCinemasNowAreLeftOut() {
        // Closed or not a cinema (corrections.json).
        for (String name : List.of("(주)케이엠티브이", "이동상영관", "떼아뜨르 이동영화",
                "씨너스 이오이(EOE)4 남산자동차극장", "KTX시네마", "건영스포렉스", "클래식시네마스페이스(주)",
                "메가박스 씨티(강남대로)")) {
            assertTrue(cinemas.stream().noneMatch(c -> c.name().equals(name)), name);
        }
    }

    @Test
    void guuiStationHasEastPoleCinema() {
        MovieCounter counter = new MovieCounter(cinemas);
        assertTrue(counter.count(stations.get("Guui")).contains("메가박스 구의이스트폴"));
    }
}

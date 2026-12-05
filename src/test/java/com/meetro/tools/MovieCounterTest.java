package com.meetro.tools;

import org.junit.jupiter.api.Test;

import java.util.List;

import static com.meetro.tools.ParkTest.north;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MovieCounterTest {

    private static final GeoPoint STATION = new GeoPoint(37.5, 127.0);

    private static List<String> count(Cinema... cinemas) {
        return new MovieCounter(List.of(cinemas)).count(STATION);
    }

    @Test
    void cinemaJustInsideCounts() {
        assertEquals(List.of("A"), count(new Cinema("A", 5, north(STATION, 699))));
    }

    @Test
    void cinemaJustOutsideDoesNotCount() {
        assertEquals(List.of(), count(new Cinema("A", 5, north(STATION, 701))));
    }

    @Test
    void eachCinemaCountsOnceWhateverItsScreens() {
        // a 20-screen cinema is still one cinema
        List<String> found = count(
                new Cinema("Big", 20, north(STATION, 100)),
                new Cinema("Small", 1, north(STATION, 200)),
                new Cinema("Far", 8, north(STATION, 2000)));
        assertEquals(List.of("Big", "Small"), found);
    }

    @Test
    void noCinemas() {
        assertEquals(List.of(), count());
    }
}

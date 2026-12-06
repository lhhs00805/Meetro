package com.meetro.tools;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds open cinemas near a station (#20).
 *
 * <p>The data file already has one entry per cinema (screens at the same point
 * are grouped), so here we only check the distance.
 */
public class MovieCounter {

    /** About a 10-minute walk, the same distance as the other purposes. */
    public static final double DISTANCE_M = 700;

    private final List<Cinema> cinemas;

    public MovieCounter(List<Cinema> cinemas) {
        this.cinemas = List.copyOf(cinemas);
    }

    /** Names of the cinemas within {@link #DISTANCE_M} of the station. */
    public List<String> count(GeoPoint station) {
        List<String> found = new ArrayList<>();
        for (Cinema cinema : cinemas) {
            if (cinema.location().distanceTo(station) <= DISTANCE_M) {
                found.add(cinema.name());
            }
        }
        return found;
    }
}

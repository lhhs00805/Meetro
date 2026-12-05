package com.meetro.tools;

import java.util.List;
import java.util.Map;

/**
 * What WalkCounter found near one station.
 *
 * @param bigParks       names of the big parks whose edge is within the distance
 *                       (a name found twice is listed once)
 * @param hanRiver       true if a Han River park entrance is within the distance
 * @param areas          park name → area in ㎡ (0 for a long path like a forest trail)
 * @param hanRiverParks  names of the Han River parks with a near entrance, e.g. "뚝섬한강공원"
 */
public record WalkResult(List<String> bigParks, boolean hanRiver,
                         Map<String, Double> areas, List<String> hanRiverParks) {

    public WalkResult {
        bigParks = List.copyOf(bigParks);
        areas = Map.copyOf(areas);
        hanRiverParks = List.copyOf(hanRiverParks);
    }

    /** A result without areas or Han River park names. */
    public WalkResult(List<String> bigParks, boolean hanRiver) {
        this(bigParks, hanRiver, Map.of(), hanRiver ? List.of("한강공원") : List.of());
    }

    /** The area of a found park in ㎡, or 0 for a long path (forest trail). */
    public double areaOf(String park) {
        return areas.getOrDefault(park, 0.0);
    }
}

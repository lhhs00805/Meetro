package com.meetro;

import java.util.List;
import java.util.Map;

/**
 * Facility scores of one station, read from a file in data/facilities/.
 *
 * @param station the station name (must match the name in the line files)
 * @param scores  purpose key (e.g. "cafe") -> score from 0 to 5
 * @param places  the places that were counted, e.g. the parks for "walk" (can be empty)
 * @param counts  purpose key -> number of places, for purposes with too many places to list (can be empty)
 */
public record Facility(String station, Map<String, Integer> scores, List<Place> places, Map<String, Integer> counts) {

    public Facility {
        scores = Map.copyOf(scores);
        places = List.copyOf(places);
        counts = Map.copyOf(counts);
    }

    /** A facility with scores only, like the hand-made files. */
    public Facility(String station, Map<String, Integer> scores) {
        this(station, scores, List.of(), Map.of());
    }

    /** Returns the score for a purpose, or 0 if the purpose is not in the data. */
    public int scoreFor(String purpose) {
        return scores.getOrDefault(purpose, 0);
    }

    /** The places counted for one purpose, in the order of the file. */
    public List<Place> placesFor(String purpose) {
        return places.stream().filter(p -> p.type().equals(purpose)).toList();
    }

    /** Why the station got its score for a purpose. Empty if the file has no places or count for it. */
    public ScoreReason reasonFor(String purpose) {
        return ScoreReason.of(placesFor(purpose), counts.get(purpose), scoreFor(purpose), purpose);
    }
}

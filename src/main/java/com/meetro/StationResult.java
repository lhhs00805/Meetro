package com.meetro;

import java.util.List;

/**
 * One recommended station, ready to be shown on any screen.
 *
 * @param rank          1, 2, or 3
 * @param station       the station name
 * @param score         total score from 0 to 100 (compared within this search)
 * @param facilityScore facility score for the chosen purpose, from 0 to 5
 * @param trips         one trip per person, in the same order as the starting stations
 * @param reason        why the station got its facility score (can be empty)
 */
public record StationResult(int rank, String station, int score, int facilityScore, List<Trip> trips,
                            ScoreReason reason) {

    /** A result without a score reason. */
    public StationResult(int rank, String station, int score, int facilityScore, List<Trip> trips) {
        this(rank, station, score, facilityScore, trips, ScoreReason.none(facilityScore, ""));
    }

    /** One person's trip to the recommended station. */
    public record Trip(String start, int stops, int minutes) {
    }
}

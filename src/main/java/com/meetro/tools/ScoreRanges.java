package com.meetro.tools;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns a count (for example, 3 cinemas) into a facility score from 0 to 5.
 *
 * <p>The ranges are the smallest counts for the scores 1, 2, 3, 4, and 5.
 * With [1, 2, 4, 7, 11]: 0 → 0, 1 → 1, 2–3 → 2, 4–6 → 3, 7–10 → 4, 11 or more → 5.
 *
 * <p>We choose the ranges together in #20 after looking at the reports, and keep them in
 * data/sources/score-ranges.json. Until then the file has no ranges, so nothing is written
 * ("report first, then write").
 */
public record ScoreRanges(List<Integer> minimums) {

    public ScoreRanges {
        minimums = List.copyOf(minimums);
        if (minimums.size() != 5) {
            throw new IllegalArgumentException("Need 5 numbers (for the scores 1 to 5), got " + minimums);
        }
        if (minimums.get(0) < 1) {
            throw new IllegalArgumentException("Score 1 must need at least 1, got " + minimums);
        }
        for (int i = 1; i < 5; i++) {
            if (minimums.get(i) <= minimums.get(i - 1)) {
                throw new IllegalArgumentException("The numbers must go up, got " + minimums);
            }
        }
    }

    /** The score for a count: how many of the minimums the count reaches. */
    public int score(int count) {
        int score = 0;
        for (int minimum : minimums) {
            if (count >= minimum) {
                score++;
            }
        }
        return score;
    }

    /**
     * Reads the ranges for the given purposes from a file like
     * {@code { "movie": [1, 2, 3, 4, 6], "walk": [1, 2, 3, 4, 5] }}.
     *
     * @throws IllegalStateException if the file or a purpose is missing, so we never
     *         write scores before the ranges are chosen
     */
    public static Map<String, ScoreRanges> load(Path file, List<String> purposes) throws IOException {
        if (!Files.exists(file)) {
            throw new IllegalStateException(file + " does not exist. Choose the score ranges in #20 first.");
        }
        JsonObject json = WalkData.read(file);
        Map<String, ScoreRanges> ranges = new LinkedHashMap<>();
        for (String purpose : purposes) {
            if (!json.has(purpose) || !json.get(purpose).isJsonArray()) {
                throw new IllegalStateException("No score ranges for \"" + purpose + "\" in " + file
                        + ". Choose them in #20 first.");
            }
            List<Integer> minimums = new ArrayList<>();
            for (JsonElement e : json.getAsJsonArray(purpose)) {
                minimums.add(e.getAsInt());
            }
            ranges.put(purpose, new ScoreRanges(minimums));
        }
        return ranges;
    }
}

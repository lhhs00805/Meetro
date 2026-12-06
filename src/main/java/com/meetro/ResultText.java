package com.meetro;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The text that users see, shared by the console and the GUI,
 * so both show the same messages and the same result format.
 * It does not print anything, so it can be tested without a screen.
 */
public final class ResultText {

    private static final Pattern KOREAN = Pattern.compile("[\\uAC00-\\uD7A3\\u3131-\\u318E]");

    private ResultText() {
    }

    /**
     * "===== Recommended stations for Cafe =====" and one block per station.
     * If the data says why a station got its facility score, a "Why this score:" line follows the score.
     */
    public static List<String> results(List<StationResult> results, String purpose) {
        List<String> lines = new ArrayList<>();
        lines.add("===== Recommended stations for " + capitalize(purpose) + " =====");
        for (StationResult r : results) {
            lines.add("");
            lines.add(r.rank() + ". " + r.station() + "  (score " + r.score() + ")");
            for (int i = 0; i < r.trips().size(); i++) {
                StationResult.Trip trip = r.trips().get(i);
                lines.add("   Person " + (i + 1) + " (" + trip.start() + "): "
                        + trip.stops() + " stops, about " + trip.minutes() + " min");
            }
            lines.add("   " + capitalize(purpose) + " score: " + r.facilityScore() + " / 5");
            if (!r.reason().isEmpty()) {
                lines.add("   Why this score: " + r.reason().text());
            }
        }
        return lines;
    }

    /** Shown when no station fits the purpose. */
    public static String noResult(String purpose) {
        return "No station has a place for \"" + purpose + "\" that everyone can reach. "
                + "Try another purpose.";
    }

    /**
     * Shown when a station name is not found.
     * Korean text gets a hint, because Korean search is not supported yet.
     */
    public static String unknownStation(String text, List<String> suggestions) {
        String message = "Unknown station: \"" + text.trim() + "\".";
        if (containsKorean(text)) {
            return message + " Please enter station names in English for now.";
        }
        if (!suggestions.isEmpty()) {
            return message + " Did you mean: " + String.join(", ", suggestions) + "?";
        }
        return message;
    }

    /** True if the text has any Korean letters, e.g. "홍익". */
    public static boolean containsKorean(String text) {
        return KOREAN.matcher(text).find();
    }

    static String capitalize(String word) {
        return Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }
}

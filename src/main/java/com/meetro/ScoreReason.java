package com.meetro;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Why a station got its facility score, so users can understand and trust it (#47).
 * For example: "노고산공원 +3, 경의선숲길 +2, 1 small park +1 (6 points, max 5)"
 * or "144 cafés within 700m (about the middle of our stations)".
 *
 * @param parts   places or groups of places with their points, e.g. "노고산공원" with 3 points
 * @param points  the points of all places added up (can be more than the score)
 * @param score   the facility score (at most {@link #MAX_SCORE})
 * @param count   the number of places for purposes with too many places to list, or null
 * @param purpose the purpose, used to name the places in {@link #text()}
 */
public record ScoreReason(List<Part> parts, int points, int score, Integer count, String purpose) {

    public static final int MAX_SCORE = 5;

    /** Words for a count of places, e.g. "144 cafés". */
    private static final Map<String, String> PLACE_WORDS = Map.of(
            "food", "restaurants", "cafe", "cafés", "movie", "cinemas",
            "karaoke", "karaoke rooms", "study", "study cafés", "walk", "parks");

    /**
     * For a count, how the score compares with our other stations. The count ranges for stores
     * are chosen so that each score has about a fifth of the stations (#20), so a store score is
     * a comparison, not an amount: 242 restaurants can still be a 1.
     */
    private static final Map<Integer, String> COMPARED = Map.of(
            1, "fewer than most of our stations",
            2, "fewer than many of our stations",
            3, "about the middle of our stations",
            4, "more than many of our stations",
            5, "more than most of our stations");

    /** Sizes in the order they are shown. */
    private static final List<String> SIZE_ORDER = List.of("big", "trail", "small");

    /**
     * One group of places, e.g. "서울숲, 어린이대공원" (+3) or "2 small parks" (+1).
     *
     * @param label   the text to show
     * @param points  the points of this group, or null if the file does not say
     */
    public record Part(String label, Integer points) {
    }

    public ScoreReason {
        parts = List.copyOf(parts);
    }

    /** No reason to show, for example a hand-made file without places. */
    public static ScoreReason none(int score, String purpose) {
        return new ScoreReason(List.of(), 0, score, null, purpose);
    }

    /**
     * Builds the reason from the places of one purpose, in the order big, trail, small.
     * Small parks are shown as a number ("2 small parks"), because many small parks count like
     * one. Other places are shown by name with the points they added, and a place of the same
     * kind that added 0 points is shown next to the place before it ("서울숲, 응봉공원 +3").
     */
    public static ScoreReason of(List<Place> places, Integer count, int score, String purpose) {
        if (places.isEmpty()) {
            return new ScoreReason(List.of(), 0, score, count, purpose);
        }
        Map<String, List<Place>> bySize = new LinkedHashMap<>();
        for (String size : SIZE_ORDER) {
            bySize.put(size, new ArrayList<>());
        }
        for (Place place : places) {
            String size = place.size() == null ? "" : place.size();
            bySize.computeIfAbsent(size, k -> new ArrayList<>()).add(place);
        }

        List<Part> parts = new ArrayList<>();
        int points = 0;
        for (Map.Entry<String, List<Place>> group : bySize.entrySet()) {
            List<Place> groupPlaces = group.getValue();
            if (groupPlaces.isEmpty()) {
                continue;
            }
            for (Place place : groupPlaces) {
                if (place.points() != null) {
                    points += place.points();
                }
            }
            if (group.getKey().equals("small") && purpose.equals("walk")) {
                // many small parks count like one, so they are shown as a number
                int n = groupPlaces.size();
                parts.add(new Part(n + (n == 1 ? " small park" : " small parks"), sumPoints(groupPlaces)));
                continue;
            }
            // A place that added points is shown on its own, like "올림픽공원 +3, 잠실한강공원 +3".
            // A place of the same kind with 0 points (a second big park) joins the place before it.
            List<String> names = new ArrayList<>();
            Integer partPoints = null;
            for (Place place : groupPlaces) {
                boolean joinsPrevious = place.points() != null && place.points() == 0 && !names.isEmpty();
                if (!joinsPrevious && !names.isEmpty() && place.points() != null) {
                    parts.add(new Part(String.join(", ", names), partPoints));
                    names = new ArrayList<>();
                }
                if (!joinsPrevious) {
                    partPoints = place.points();
                }
                names.add(place.name());
            }
            parts.add(new Part(String.join(", ", names), partPoints));
        }
        return new ScoreReason(parts, points, score, count, purpose);
    }

    /** The points of the places added up, or null if none of them has points. */
    private static Integer sumPoints(List<Place> places) {
        Integer sum = null;
        for (Place place : places) {
            if (place.points() != null) {
                sum = (sum == null ? 0 : sum) + place.points();
            }
        }
        return sum;
    }

    /** True if there is nothing to explain. */
    public boolean isEmpty() {
        return parts.isEmpty() && count == null;
    }

    /** True if the points add up to more than the score, because the score is at most 5. */
    public boolean capped() {
        return points > score;
    }

    /** The reason as one line of text, or "" if there is nothing to explain. */
    public String text() {
        if (parts.isEmpty()) {
            if (count == null) {
                return "";
            }
            String text = count + " " + PLACE_WORDS.getOrDefault(purpose, "places") + " within 700m";
            return COMPARED.containsKey(score) ? text + " (" + COMPARED.get(score) + ")" : text;
        }
        List<String> items = new ArrayList<>();
        for (Part part : parts) {
            items.add(part.points() == null ? part.label() : part.label() + " +" + part.points());
        }
        String text = String.join(", ", items);
        if (capped()) {
            text += " (" + points + " points, max " + MAX_SCORE + ")";
        }
        return text;
    }
}

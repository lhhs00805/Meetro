package com.meetro;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Finds stations by the name a user types.
 * Upper/lower case, spaces, and symbols are ignored:
 * "hongik univ" -> "Hongik Univ.", "childrens grand park" -> "Children's Grand Park".
 * The part in parentheses is optional: "euljiro 3-ga" -> "Euljiro 3(sam)-ga".
 *
 * It does not print anything, so the console and a future GUI can both use it.
 */
public class StationMatcher {

    private static final int MAX_SUGGESTIONS = 5;

    private final List<String> stations;
    private final Map<String, String> stationByKey = new HashMap<>();

    public StationMatcher(SubwayGraph graph) {
        this.stations = graph.stations().stream().sorted().toList();
        for (String station : stations) {
            stationByKey.put(normalize(station), station);
            // Also find "Euljiro 3(sam)-ga" when the user types "Euljiro 3-ga"
            stationByKey.putIfAbsent(normalize(withoutParentheses(station)), station);
        }
    }

    /** Returns the station name, or null if no station matches. */
    public String find(String text) {
        String key = normalize(text);
        return key.isEmpty() ? null : stationByKey.get(key);
    }

    /** Up to 5 stations whose name contains the text, e.g. "hongik" -> ["Hongik Univ."]. */
    public List<String> suggest(String text) {
        String key = normalize(text);
        if (key.isEmpty()) {
            return List.of();
        }
        return stations.stream()
                .filter(s -> normalize(s).contains(key) || normalize(withoutParentheses(s)).contains(key))
                .limit(MAX_SUGGESTIONS)
                .toList();
    }

    /** All station names, sorted A to Z. */
    public List<String> allStations() {
        return stations;
    }

    /** "Euljiro 3(sam)-ga" -> "Euljiro 3-ga". */
    static String withoutParentheses(String text) {
        return text.replaceAll("\\(.*?\\)", "");
    }

    /** Lower case, only letters and digits: "Children's Grand Park" -> "childrensgrandpark". */
    static String normalize(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}

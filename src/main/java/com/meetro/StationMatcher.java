package com.meetro;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Finds stations by the name a user types, in English or Korean.
 * Upper/lower case, spaces, and symbols are ignored:
 * "hongik univ" -> "Hongik Univ.", "childrens grand park" -> "Children's Grand Park".
 * The part in parentheses is optional: "euljiro 3-ga" -> "Euljiro 3(sam)-ga".
 * Korean names work with or without "역": "강남", "강남역" -> "Gangnam".
 *
 * It does not print anything, so the console and the GUI can both use it.
 */
public class StationMatcher {

    private static final int MAX_SUGGESTIONS = 5;

    private final List<String> stations;
    private final Map<String, String> stationByKey = new HashMap<>();
    private final Map<String, String> koreanByStation = new HashMap<>();

    public StationMatcher(SubwayGraph graph) {
        this(graph, Map.of());
    }

    public StationMatcher(SubwayGraph graph,
                          Map<String, String> koreanNames) {
        this.stations = graph.stations().stream().sorted().toList();

        for (String station : stations) {
            stationByKey.put(normalize(station), station);
            // Also find "Euljiro 3(sam)-ga" when the user types "Euljiro 3-ga"
            stationByKey.putIfAbsent(
                    normalize(withoutParentheses(station)), station);
        }

        for (String station : stations) {
            String korean = koreanNames.get(station);

            if (korean != null && !korean.isBlank()) {
                String key = normalize(korean);

                if (!key.isEmpty()) {
                    koreanByStation.put(station, key);
                    stationByKey.putIfAbsent(key, station);
                    stationByKey.putIfAbsent(key + "역", station);
                }
            }
        }
    }

    /** Returns the canonical station name, or null if not found. */
    public String find(String text) {
        String key = normalize(text);
        return key.isEmpty() ? null : stationByKey.get(key);
    }

    /**
     * Up to 5 stations whose English or Korean name contains the text,
     * e.g. "hongik" -> ["Hongik Univ."], "강" -> ["Gangbyeon", "Gangnam", ...].
     */
    public List<String> suggest(String text) {
        String key = normalize(text);

        if (key.isEmpty()) {
            return List.of();
        }

        return stations.stream()
                .filter(s -> normalize(s).contains(key)
                        || normalize(withoutParentheses(s)).contains(key)
                        || koreanByStation.getOrDefault(s, "").contains(key))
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

    /**
     * Lower case, only letters (English and Korean) and digits:
     * "Children's Grand Park" -> "childrensgrandpark", "을지로 3가" -> "을지로3가".
     */
    static String normalize(String text) {
        if (text == null) {
            return "";
        }

        return text.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9가-힣ㄱ-ㅎㅏ-ㅣ]", "");
    }
}

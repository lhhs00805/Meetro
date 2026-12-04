package com.meetro;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Finds stations by English or Korean names.
 * Case, spaces, and symbols are ignored.
 * Korean names can be entered with or without the suffix "역".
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

    /** Returns up to 5 matching station suggestions. */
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

    static String withoutParentheses(String text) {
        return text.replaceAll("\\(.*?\\)", "");
    }

    static String normalize(String text) {
        if (text == null) {
            return "";
        }

        return text.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9가-힣ㄱ-ㅎㅏ-ㅣ]", "");
    }
}

package com.meetro.tools;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds big parks and Han River park entrances near a station (#20).
 *
 * <p>Rules:
 * <ul>
 *   <li>A big park (10,000㎡ or more; the data files only have these) counts
 *       if its edge is within {@link #DISTANCE_M}.</li>
 *   <li>Parks with the same name near one station count once, because the same
 *       park can be in two datasets or split into several rows.</li>
 *   <li>A Han River park counts if one of its entrances (나들목) is within
 *       {@link #DISTANCE_M}.</li>
 * </ul>
 */
public class WalkCounter {

    /** About a 10-minute walk, the same distance as the other purposes. */
    public static final double DISTANCE_M = 700;

    private final List<Park> parks;
    private final List<GeoPoint> entrances;

    public WalkCounter(List<Park> parks, List<GeoPoint> entrances) {
        this.parks = List.copyOf(parks);
        this.entrances = List.copyOf(entrances);
    }

    public WalkResult count(GeoPoint station) {
        // key: normalized name, value: the name we show (the first one found)
        Map<String, String> found = new LinkedHashMap<>();
        for (Park park : parks) {
            if (park.edgeDistanceFrom(station) <= DISTANCE_M) {
                found.putIfAbsent(sameParkKey(park.name()), park.name());
            }
        }

        boolean hanRiver = false;
        for (GeoPoint entrance : entrances) {
            if (entrance.distanceTo(station) <= DISTANCE_M) {
                hanRiver = true;
                break;
            }
        }
        return new WalkResult(new ArrayList<>(found.values()), hanRiver);
    }

    /**
     * Makes names of the same park equal, for example
     * "송파나루근린공원(석촌호수)" and "송파나루" both become "송파나루".
     * It removes spaces, text in () and <>, and common park words.
     */
    static String sameParkKey(String name) {
        String key = name.replaceAll("\\(.*?\\)|<.*?>|\\s", "");
        for (String word : List.of("도시자연공원", "근린공원", "체육공원", "생태공원", "공원")) {
            key = key.replace(word, "");
        }
        // A name that is only a park word (e.g. "근린공원") keeps its original form.
        return key.isEmpty() ? name : key;
    }
}

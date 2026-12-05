package com.meetro.tools;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Reads station coordinates ("lat", "lng") from the line files (#32).
 * A transfer station is in two files with the same values, so it is kept once.
 */
public final class StationLocations {

    private StationLocations() {
    }

    /** Station name → location, in the order of the line files. */
    public static Map<String, GeoPoint> load(Path linesDirectory) throws IOException {
        Map<String, GeoPoint> stations = new LinkedHashMap<>();
        try (Stream<Path> files = Files.list(linesDirectory)) {
            for (Path file : files.filter(f -> f.toString().endsWith(".json")).sorted().toList()) {
                for (JsonElement e : WalkData.read(file).getAsJsonArray("stations")) {
                    JsonObject s = e.getAsJsonObject();
                    stations.putIfAbsent(s.get("name").getAsString(), WalkData.point(s));
                }
            }
        }
        return stations;
    }
}

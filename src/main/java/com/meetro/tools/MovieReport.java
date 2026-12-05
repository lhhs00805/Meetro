package com.meetro.tools;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Writes the cinemas near every station to target/movie-report.md (UTF-8),
 * so we can choose the 0–5 movie score ranges together in #20.
 *
 * <p>Run from the project folder:
 * {@code mvn -q compile exec:java "-Dexec.mainClass=com.meetro.tools.MovieReport"}
 */
public class MovieReport {

    public static void main(String[] args) throws Exception {
        Path data = Path.of("data");
        Map<String, GeoPoint> stations = StationLocations.load(data.resolve("lines"));
        MovieCounter counter = new MovieCounter(MovieData.loadCinemas(data.resolve("sources")));

        List<String> rows = new ArrayList<>();
        rows.add("| Station | Cinemas | Names |");
        rows.add("| --- | --- | --- |");
        for (Map.Entry<String, GeoPoint> station : stations.entrySet()) {
            List<String> found = counter.count(station.getValue());
            rows.add(String.format("| %s | %d | %s |",
                    station.getKey(), found.size(), String.join(", ", found)));
        }

        Path out = Path.of("target", "movie-report.md");
        Files.createDirectories(out.getParent());
        Files.write(out, rows, StandardCharsets.UTF_8);
        System.out.println("Wrote " + stations.size() + " stations to " + out);
    }
}

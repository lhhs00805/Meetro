package com.meetro.tools;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Writes what WalkCounter finds for every station to target/walk-report.md,
 * as a Markdown table, so we can choose the 0–5 walk score ranges together in #20.
 * The file is UTF-8, so Korean park names show correctly on GitHub even when
 * the console cannot show them.
 *
 * <p>Run from the project folder:
 * {@code mvn -q compile exec:java "-Dexec.mainClass=com.meetro.tools.WalkReport"}
 */
public class WalkReport {

    public static void main(String[] args) throws Exception {
        Path data = Path.of("data");
        Map<String, GeoPoint> stations = StationLocations.load(data.resolve("lines"));
        WalkCounter counter = WalkCounter.withParkNames(
                WalkData.loadParks(data.resolve("sources")),
                WalkData.loadHanRiverEntrances(data.resolve("sources")));

        List<String> rows = new ArrayList<>();
        rows.add("| Station | Big parks | Han River | Parks |");
        rows.add("| --- | --- | --- | --- |");
        for (Map.Entry<String, GeoPoint> station : stations.entrySet()) {
            WalkResult result = counter.count(station.getValue());
            List<String> parks = new ArrayList<>();
            for (String park : result.bigParks()) {
                // the area helps us choose the size of a "very big" park in #20
                double area = result.areaOf(park);
                parks.add(park + (area == 0 ? " (trail)" : String.format(" (%.1fha)", area / 10_000)));
            }
            rows.add(String.format("| %s | %d | %s | %s |",
                    station.getKey(),
                    result.bigParks().size(),
                    result.hanRiver() ? String.join(", ", result.hanRiverParks()) : "-",
                    String.join(", ", parks)));
        }

        Path out = Path.of("target", "walk-report.md");
        Files.createDirectories(out.getParent());
        Files.write(out, rows, StandardCharsets.UTF_8);
        System.out.println("Wrote " + stations.size() + " stations to " + out);
    }
}

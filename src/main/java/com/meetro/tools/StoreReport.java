package com.meetro.tools;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Counts food, cafe, karaoke, and study for every station with the public data API
 * and writes target/store-report.md, so we can choose the score ranges together in #20.
 * It does not change any facility files.
 *
 * <p>Needs the DATA_GO_KR_KEY environment variable. Run from the project folder:
 * {@code mvn -q compile exec:java "-Dexec.mainClass=com.meetro.tools.StoreReport"}
 */
public class StoreReport {

    public static void main(String[] args) throws Exception {
        Map<String, GeoPoint> stations = StationLocations.load(Path.of("data", "lines"));
        StoreApi api = StoreApi.fromEnvironment();

        List<String> rows = new ArrayList<>();
        rows.add("| Station | All stores | food | cafe | karaoke | study |");
        rows.add("| --- | --- | --- | --- | --- | --- |");
        for (Map.Entry<String, GeoPoint> station : stations.entrySet()) {
            GeoPoint point = station.getValue();
            List<Store> stores = api.storesNear(point.lat(), point.lng());
            rows.add(String.format("| %s | %d | %d | %d | %d | %d |",
                    station.getKey(), stores.size(),
                    StoreCounter.count(stores, "food"),
                    StoreCounter.count(stores, "cafe"),
                    StoreCounter.count(stores, "karaoke"),
                    StoreCounter.count(stores, "study")));
            System.out.println(station.getKey() + ": done");
        }

        Path out = Path.of("target", "store-report.md");
        Files.createDirectories(out.getParent());
        Files.write(out, rows, StandardCharsets.UTF_8);
        System.out.println("Wrote " + stations.size() + " stations to " + out);
    }
}
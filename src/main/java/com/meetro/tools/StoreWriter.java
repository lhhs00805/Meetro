package com.meetro.tools;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes the food, cafe, karaoke, and study scores and counts of every station to
 * data/facilities/ (#20). It changes only these four purposes, their counts, and its own part of
 * "source", and keeps movie and walk from FacilityWriter and anything else in the files
 * (FacilityFile.write from #48 and #55).
 *
 * <p>It gets the stores of all 64 stations first, and writes only when every station worked,
 * so a failed request never leaves some files new and some old, and never writes 0.
 *
 * <p>Needs the DATA_GO_KR_KEY environment variable. Run from the project folder:
 * {@code mvn -q compile exec:java "-Dexec.mainClass=com.meetro.tools.StoreWriter"}
 */
public class StoreWriter {

    /** Gets the stores near one station. The real one calls the API, and tests give fake stores. */
    interface StoreSource {
        List<Store> storesNear(GeoPoint point) throws IOException, InterruptedException;
    }

    public static void main(String[] args) throws Exception {
        StoreApi api = StoreApi.fromEnvironment();
        Path data = Path.of("data");
        int newFiles = run(data, point -> api.storesNear(point.lat(), point.lng()), LocalDate.now());
        System.out.println("Wrote food, cafe, karaoke, and study for every station (" + newFiles
                + " new files) in " + data.resolve("facilities"));
    }

    /**
     * Gets and counts the stores of every station, then writes the files.
     *
     * @return the number of new files
     */
    static int run(Path data, StoreSource source, LocalDate today) throws IOException, InterruptedException {
        StoreRule rule = StoreRule.load(data.resolve("sources").resolve("score-rules.json"));
        Map<String, GeoPoint> stations = StationLocations.load(data.resolve("lines"));

        // 1. Get and count every station. If one request fails, it stops here and writes nothing.
        Map<String, Map<String, Integer>> countsByStation = new LinkedHashMap<>();
        for (Map.Entry<String, GeoPoint> station : stations.entrySet()) {
            Map<String, Integer> counts = counts(source.storesNear(station.getValue()));
            countsByStation.put(station.getKey(), counts);
            System.out.println(station.getKey() + ": " + counts);
        }

        // 2. Write the files.
        Path directory = data.resolve("facilities");
        Map<String, Path> files = FacilityFile.findFiles(directory);
        String ownPart = "food, cafe, karaoke, study: stores within 700m from 소상공인시장진흥공단 상가(상권)정보"
                + " (public data API), scored with score-rules.json (" + today + ")";
        String updated = YearMonth.from(today).toString();
        int newFiles = 0;
        for (Map.Entry<String, Map<String, Integer>> station : countsByStation.entrySet()) {
            Map<String, Integer> counts = station.getValue();
            if (FacilityFile.write(directory, files, station.getKey(), scores(counts, rule),
                    List.of(), counts, ownPart, updated)) {
                newFiles++;
            }
        }
        return newFiles;
    }

    /** The number of stores for each purpose, e.g. { food=242, cafe=58, karaoke=1, study=3 }. */
    static Map<String, Integer> counts(List<Store> stores) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String purpose : StoreRule.PURPOSES) {
            counts.put(purpose, StoreCounter.count(stores, purpose));
        }
        return counts;
    }

    /** The four scores for the counts, e.g. { food=1, cafe=1, karaoke=1, study=2 }. */
    static Map<String, Integer> scores(Map<String, Integer> counts, StoreRule rule) {
        Map<String, Integer> scores = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> count : counts.entrySet()) {
            scores.put(count.getKey(), rule.score(count.getKey(), count.getValue()));
        }
        return scores;
    }
}
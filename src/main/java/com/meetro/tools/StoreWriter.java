package com.meetro.tools;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes the food, cafe, karaoke, and study scores of every station to data/facilities/ (#20).
 * It changes only these four purposes and its own part of "source", and keeps movie and walk
 * from FacilityWriter and anything else in the files (FacilityFile.write from #48).
 *
 * <p>It gets the stores of all 64 stations first, and writes only when every station worked,
 * so a failed request never leaves some files new and some old, and never writes 0.
 *
 * <p>Needs the DATA_GO_KR_KEY environment variable. Run from the project folder:
 * {@code mvn -q compile exec:java "-Dexec.mainClass=com.meetro.tools.StoreWriter"}
 */
public class StoreWriter {

    public static void main(String[] args) throws Exception {
        Path data = Path.of("data");
        StoreRule rule = StoreRule.load(data.resolve("sources").resolve("score-rules.json"));
        Map<String, GeoPoint> stations = StationLocations.load(data.resolve("lines"));
        StoreApi api = StoreApi.fromEnvironment();

        // 1. Get and score every station. If one request fails, it stops here and writes nothing.
        Map<String, Map<String, Integer>> scoresByStation = new LinkedHashMap<>();
        for (Map.Entry<String, GeoPoint> station : stations.entrySet()) {
            GeoPoint point = station.getValue();
            List<Store> stores = api.storesNear(point.lat(), point.lng());
            scoresByStation.put(station.getKey(), scores(stores, rule));
            System.out.println(station.getKey() + ": " + scoresByStation.get(station.getKey()));
        }

        // 2. Write the files.
        Path directory = data.resolve("facilities");
        Map<String, Path> files = FacilityFile.findFiles(directory);
        String ownPart = "food, cafe, karaoke, study: stores within 700m from 소상공인시장진흥공단 상가(상권)정보"
                + " (public data API), scored with score-rules.json (" + LocalDate.now() + ")";
        String updated = YearMonth.now().toString();
        int newFiles = 0;
        for (Map.Entry<String, Map<String, Integer>> station : scoresByStation.entrySet()) {
            if (FacilityFile.write(directory, files, station.getKey(), station.getValue(),
                    List.of(), ownPart, updated)) {
                newFiles++;
            }
        }
        System.out.println("Wrote food, cafe, karaoke, and study scores for " + scoresByStation.size()
                + " stations (" + newFiles + " new files) in " + directory);
    }

    /** The four scores for one station's stores, e.g. { food=2, cafe=1, karaoke=1, study=2 }. */
    static Map<String, Integer> scores(List<Store> stores, StoreRule rule) {
        Map<String, Integer> scores = new LinkedHashMap<>();
        for (String purpose : StoreRule.PURPOSES) {
            scores.put(purpose, rule.score(purpose, StoreCounter.count(stores, purpose)));
        }
        return scores;
    }
}
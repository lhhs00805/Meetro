package com.meetro.tools;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.meetro.Facility;
import com.meetro.JsonLoader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FacilityFileTest {

    private static final Path FACILITIES = Path.of("data", "facilities");

    private static final String HAND_MADE = """
            {
              "station": "Gongneung",
              "updated": "2026-11",
              "source": "Naver Map search within 700m of the station, checked 2026-11-19",
              "facilities": { "food": 5, "cafe": 5, "movie": 0, "karaoke": 5, "study": 5, "walk": 3 },
              "places": []
            }""";

    private static final List<String> MOVIE_WALK = List.of("movie", "walk");

    private static Map<String, Integer> scores(int movie, int walk) {
        Map<String, Integer> scores = new LinkedHashMap<>();
        scores.put("movie", movie);
        scores.put("walk", walk);
        return scores;
    }

    private static JsonObject place(String name, String type, String size) {
        JsonObject place = new JsonObject();
        place.addProperty("name", name);
        place.addProperty("type", type);
        if (size != null) {
            place.addProperty("size", size);
        }
        return place;
    }

    @Test
    void fileNamesFollowTheRulesInContributing() {
        assertEquals("hongik-univ.json", FacilityFile.fileName("Hongik Univ."));
        assertEquals("euljiro-3-ga.json", FacilityFile.fileName("Euljiro 3(sam)-ga"));
        assertEquals("children-s-grand-park.json", FacilityFile.fileName("Children's Grand Park"));
        assertEquals("seoul-nat-l-univ-of-education.json", FacilityFile.fileName("Seoul Nat'l Univ. of Education"));
    }

    @Test
    void everyExistingFileHasTheNameFromTheRules() throws IOException {
        for (Map.Entry<String, Path> e : FacilityFile.findFiles(FACILITIES).entrySet()) {
            assertEquals(e.getValue().getFileName().toString(), FacilityFile.fileName(e.getKey()));
        }
    }

    @Test
    void formatKeepsTheLayoutOfEveryExistingFile() throws IOException {
        // Writing a file back without changes must not change a single character,
        // so a Git diff shows only the scores that changed.
        try (Stream<Path> files = Files.list(FACILITIES)) {
            for (Path file : files.filter(f -> f.toString().endsWith(".json")).toList()) {
                String text = Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n");
                JsonObject json = JsonParser.parseString(text).getAsJsonObject();
                assertEquals(text.strip(), FacilityFile.format(json), file.toString());
            }
        }
    }

    @Test
    void updateChangesOnlyMovieAndWalk() {
        JsonObject old = JsonParser.parseString(HAND_MADE).getAsJsonObject();
        JsonObject updated = FacilityFile.update(old, "Gongneung", scores(1, 2), List.of(), "movie, walk: test", "2026-12");

        JsonObject facilities = updated.getAsJsonObject("facilities");
        assertEquals(1, facilities.get("movie").getAsInt());
        assertEquals(2, facilities.get("walk").getAsInt());
        assertEquals(5, facilities.get("food").getAsInt());
        assertEquals(5, facilities.get("karaoke").getAsInt());
        assertEquals(6, facilities.size());
        assertEquals("2026-12", updated.get("updated").getAsString());
        assertTrue(updated.getAsJsonArray("places").isEmpty());
    }

    @Test
    void aNewFileHasOnlyItsOwnPurposes() {
        JsonObject created = FacilityFile.update(null, "Seongsu", scores(0, 1), List.of(), "movie, walk: test", "2026-12");

        assertEquals("Seongsu", created.get("station").getAsString());
        assertEquals("movie, walk: test", created.get("source").getAsString());
        assertEquals(List.of("movie", "walk"), List.copyOf(created.getAsJsonObject("facilities").keySet()));
        assertTrue(created.getAsJsonArray("places").isEmpty());
    }

    @Test
    void handCollectedSourceNowDescribesOnlyTheOtherPurposes() {
        String merged = FacilityFile.mergeSource(
                "Naver Map search within 700m of the station, checked 2026-11-19", "movie, walk: new", MOVIE_WALK);
        assertEquals("food, cafe, karaoke, study: Naver Map search within 700m of the station, checked 2026-11-19"
                + " | movie, walk: new", merged);
    }

    @Test
    void onlyOwnPartOfSourceIsReplaced() {
        String merged = FacilityFile.mergeSource(
                "food, cafe, karaoke, study: store data | movie, walk: old", "movie, walk: new", MOVIE_WALK);
        assertEquals("food, cafe, karaoke, study: store data | movie, walk: new", merged);
    }

    @Test
    void storeToolPartGoesFirstEvenWhenItIsWrittenSecond() {
        // The store tool uses the same rule, so the order does not depend on which tool runs first.
        String merged = FacilityFile.mergeSource("movie, walk: ours", "food, cafe, karaoke, study: store data",
                List.of("food", "cafe", "karaoke", "study"));
        assertEquals("food, cafe, karaoke, study: store data | movie, walk: ours", merged);
    }

    @Test
    void updateRefusesAFileOfAnotherStation() {
        JsonObject old = JsonParser.parseString(HAND_MADE).getAsJsonObject();
        assertThrows(IllegalArgumentException.class,
                () -> FacilityFile.update(old, "Hagye", scores(0, 0), List.of(), "movie, walk: test", "2026-12"));
    }

    @Test
    void writeUpdatesOldFilesAndMakesNewOnes(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve("gongneung.json"), HAND_MADE, StandardCharsets.UTF_8);
        Map<String, Path> files = FacilityFile.findFiles(dir);

        assertFalse(FacilityFile.write(dir, files, "Gongneung", scores(0, 2), List.of(), "movie, walk: test", "2026-12"));
        assertTrue(FacilityFile.write(dir, files, "Euljiro 3(sam)-ga", scores(4, 1),
                List.of(place("명보", "movie", null)), "movie, walk: test", "2026-12"));

        assertTrue(Files.exists(dir.resolve("euljiro-3-ga.json")));
        // Meetro can still read both files.
        Map<String, Facility> loaded = new LinkedHashMap<>();
        for (Facility f : JsonLoader.loadFacilities(dir)) {
            loaded.put(f.station(), f);
        }
        assertEquals(5, loaded.get("Gongneung").scoreFor("food"));
        assertEquals(2, loaded.get("Gongneung").scoreFor("walk"));
        assertEquals(4, loaded.get("Euljiro 3(sam)-ga").scoreFor("movie"));
        assertEquals(0, loaded.get("Euljiro 3(sam)-ga").scoreFor("food"));
    }

    @Test
    void ownPlacesAreReplacedAndOtherPlacesAreKept() {
        JsonArray old = new JsonArray();
        old.add(place("old park", "walk", "small"));
        old.add(place("some cafe", "cafe", null));
        JsonArray merged = FacilityFile.mergePlaces(old,
                List.of(place("서울숲", "walk", "big"), place("CGV 강남", "movie", null)), Set.of("movie", "walk"));

        // sorted by the order of the purposes: cafe, movie, walk
        assertEquals(List.of("some cafe", "CGV 강남", "서울숲"),
                merged.asList().stream().map(e -> e.getAsJsonObject().get("name").getAsString()).toList());
    }

    @Test
    void placesAreWrittenOnePerLine() {
        JsonObject created = FacilityFile.update(null, "Ttukseom", scores(0, 3),
                List.of(place("서울숲", "walk", "big"), place("뚝섬한강공원", "walk", "big")),
                "movie, walk: test", "2026-12");
        String text = FacilityFile.format(created);

        assertTrue(text.contains("""
                  "places": [
                    { "name": "서울숲", "type": "walk", "size": "big" },
                    { "name": "뚝섬한강공원", "type": "walk", "size": "big" }
                  ]
                }"""), text);
        // and it can be read back
        assertEquals(2, JsonParser.parseString(text).getAsJsonObject().getAsJsonArray("places").size());
    }

    @Test
    void ownCountsAreReplacedAndOtherCountsAreKept() {
        JsonObject old = JsonParser.parseString("""
                { "station": "Sinchon", "facilities": { "cafe": 3, "movie": 1 }, "counts": { "cafe": 100, "movie": 9 } }
                """).getAsJsonObject();
        Map<String, Integer> cafe = Map.of("cafe", 4);
        JsonObject updated = FacilityFile.update(old, "Sinchon", cafe, List.of(), Map.of("cafe", 144),
                "food, cafe, karaoke, study: test", "2026-12");

        assertEquals(144, updated.getAsJsonObject("counts").get("cafe").getAsInt());
        assertEquals(9, updated.getAsJsonObject("counts").get("movie").getAsInt());
        assertTrue(FacilityFile.format(updated).contains("\"counts\": { \"cafe\": 144, \"movie\": 9 }"));
    }

    @Test
    void countsAreLeftOutWhenThereAreNone() {
        JsonObject old = JsonParser.parseString("""
                { "station": "Sinchon", "facilities": { "cafe": 3 }, "counts": { "cafe": 100 } }
                """).getAsJsonObject();
        JsonObject updated = FacilityFile.update(old, "Sinchon", Map.of("cafe", 4), List.of(), Map.of(),
                "food, cafe, karaoke, study: test", "2026-12");

        assertFalse(updated.has("counts"));
    }
}

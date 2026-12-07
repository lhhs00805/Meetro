package com.meetro.tools;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs StoreWriter on a copy of the data folder with fake stores, so it needs no key and no
 * internet, and the real facility files are never changed.
 */
class StoreWriterTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 7);

    /** One store for food, cafe, and karaoke, and none for study. */
    private static final List<Store> STORES = List.of(
            new Store("김밥천국", "I2", "I201", "I20101"),
            new Store("스타벅스", "I2", "I212", "I21201"),
            new Store("코인노래방", "R1", "R104", "R10407"));

    /** A Jamsillaru file as FacilityWriter writes it: movie and walk, with walk places. */
    private static final String JAMSILLARU = """
            {
              "station": "Jamsillaru",
              "updated": "2026-12",
              "source": "movie, walk: test data",
              "facilities": { "movie": 0, "walk": 5 },
              "places": [
                { "name": "올림픽공원", "type": "walk", "size": "big", "points": 3 }
              ]
            }
            """;

    /** Copies the line files and score-rules.json, and adds the Jamsillaru file. */
    private static Path copyData(Path dir) throws IOException {
        Path data = dir.resolve("data");
        Path lines = Files.createDirectories(data.resolve("lines"));
        try (var files = Files.list(Path.of("data", "lines"))) {
            for (Path file : files.toList()) {
                Files.copy(file, lines.resolve(file.getFileName()));
            }
        }
        Files.createDirectories(data.resolve("sources"));
        Files.copy(Path.of("data", "sources", "score-rules.json"),
                data.resolve("sources").resolve("score-rules.json"));
        Files.createDirectories(data.resolve("facilities"));
        Files.writeString(data.resolve("facilities").resolve("jamsillaru.json"), JAMSILLARU);
        return data;
    }

    @Test
    void keepsMovieAndWalkAndSavesScoresAndCounts(@TempDir Path dir) throws Exception {
        Path data = copyData(dir);
        int newFiles = StoreWriter.run(data, point -> STORES, TODAY);

        JsonObject file = WalkData.read(data.resolve("facilities").resolve("jamsillaru.json"));
        JsonObject facilities = file.getAsJsonObject("facilities");
        // movie and walk from FacilityWriter are kept
        assertEquals(0, facilities.get("movie").getAsInt());
        assertEquals(5, facilities.get("walk").getAsInt());
        assertEquals("올림픽공원", file.getAsJsonArray("places").get(0).getAsJsonObject().get("name").getAsString());
        // 1 store is score 1, and no study café is score 0
        assertEquals(1, facilities.get("food").getAsInt());
        assertEquals(1, facilities.get("cafe").getAsInt());
        assertEquals(1, facilities.get("karaoke").getAsInt());
        assertEquals(0, facilities.get("study").getAsInt());
        // the counts are saved, so a result can say how many places there are
        JsonObject counts = file.getAsJsonObject("counts");
        assertEquals(1, counts.get("cafe").getAsInt());
        assertEquals(0, counts.get("study").getAsInt());
        // both tools have their part in "source"
        String source = file.get("source").getAsString();
        assertTrue(source.startsWith("food, cafe, karaoke, study:"), source);
        assertTrue(source.contains("movie, walk: test data"), source);
        // Jamsillaru had a file, and the other stations get new files
        try (var files = Files.list(data.resolve("facilities"))) {
            assertEquals(newFiles + 1, files.count());
        }
    }

    @Test
    void aFailedRequestChangesNoFile(@TempDir Path dir) throws Exception {
        Path data = copyData(dir);
        Path jamsillaru = data.resolve("facilities").resolve("jamsillaru.json");
        int[] calls = {0};

        assertThrows(IOException.class, () -> StoreWriter.run(data, point -> {
            calls[0]++;
            if (calls[0] == 5) {
                throw new IOException("The API answered with HTTP 500");
            }
            return STORES;
        }, TODAY));

        // the old file is the same, and no new file was made
        assertEquals(JAMSILLARU, Files.readString(jamsillaru));
        try (var files = Files.list(data.resolve("facilities"))) {
            assertEquals(1, files.count());
        }
        assertFalse(Files.exists(data.resolve("facilities").resolve("gangnam.json")));
    }
}
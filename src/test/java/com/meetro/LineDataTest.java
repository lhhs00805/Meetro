package com.meetro;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks the real line files in data/lines/.
 * The app reads only "name" now, but the collection tool and the movie/walk code
 * in #20 need "ko", "lat", and "lng", so we check them here.
 */
class LineDataTest {

    private static final Path LINES = Path.of("data", "lines");

    /** One station row: the file it came from and its JSON object. */
    private record Row(String file, JsonObject station) {
        String name() { return station.get("name").getAsString(); }
    }

    private static final List<Row> rows = new ArrayList<>();
    private static final List<JsonObject> files = new ArrayList<>();

    @BeforeAll
    static void readLineFiles() throws IOException {
        try (Stream<Path> paths = Files.list(LINES)) {
            for (Path path : paths.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                JsonObject json = JsonParser.parseString(
                        Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
                files.add(json);
                for (JsonElement element : json.getAsJsonArray("stations")) {
                    rows.add(new Row(path.getFileName().toString(), element.getAsJsonObject()));
                }
            }
        }
        assertFalse(rows.isEmpty(), "No stations found in " + LINES);
    }

    @Test
    void everyLineFileHasSource() {
        for (JsonObject file : files) {
            assertTrue(file.has("source") && !file.get("source").getAsString().isBlank(),
                    file.get("line").getAsString() + " has no source");
        }
    }

    @Test
    void everyStationHasKoreanName() {
        for (Row row : rows) {
            assertTrue(row.station().has("ko"), row.name() + " in " + row.file() + " has no ko");
            String ko = row.station().get("ko").getAsString();
            // At least one Hangul syllable, so an English name copied by mistake fails.
            assertTrue(ko.matches(".*[가-힣].*"), row.name() + " has ko \"" + ko + "\"");
        }
    }

    @Test
    void everyStationIsInsideSeoul() {
        for (Row row : rows) {
            assertTrue(row.station().has("lat") && row.station().has("lng"),
                    row.name() + " in " + row.file() + " has no coordinates");
            double lat = row.station().get("lat").getAsDouble();
            double lng = row.station().get("lng").getAsDouble();
            // A box around Seoul. Swapped lat and lng would fail here.
            assertTrue(lat > 37.4 && lat < 37.75, row.name() + " has lat " + lat);
            assertTrue(lng > 126.7 && lng < 127.3, row.name() + " has lng " + lng);
        }
    }

    @Test
    void transferStationHasSameValuesInEveryLineFile() {
        Map<String, Row> first = new HashMap<>();
        int transfers = 0;
        for (Row row : rows) {
            Row seen = first.putIfAbsent(row.name(), row);
            if (seen == null) {
                continue;
            }
            transfers++;
            for (String field : List.of("ko", "lat", "lng")) {
                assertEquals(seen.station().get(field), row.station().get(field),
                        row.name() + ": " + field + " is different in "
                                + seen.file() + " and " + row.file());
            }
        }
        // Konkuk Univ. is in both line2.json and line7.json.
        assertTrue(transfers >= 1, "Expected at least one transfer station");
    }

    @Test
    void differentStationsHaveDifferentKoreanNames() {
        Map<String, String> nameByKo = new HashMap<>();
        for (Row row : rows) {
            String ko = row.station().get("ko").getAsString();
            String other = nameByKo.putIfAbsent(ko, row.name());
            assertTrue(other == null || other.equals(row.name()),
                    "\"" + ko + "\" is used for both " + other + " and " + row.name());
        }
    }

    @Test
    void konkukUsesMidpointOfLine2AndLine7Rows() {
        // Source rows (서울시 역사마스터 정보):
        // Line 2: 37.540373, 127.069191 / Line 7: 37.540786, 127.071011
        JsonObject konkuk = rows.stream()
                .filter(row -> row.name().equals("Konkuk Univ."))
                .findFirst().orElseThrow().station();
        assertEquals((37.540373 + 37.540786) / 2, konkuk.get("lat").getAsDouble(), 0.000001);
        assertEquals((127.069191 + 127.071011) / 2, konkuk.get("lng").getAsDouble(), 0.000001);
    }
}

package com.meetro;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void loadLinesWithoutElevator() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("lines"));

        Files.writeString(directory.resolve("line7.json"), """
                {
                  "line": "Line 7",
                  "circular": false,
                  "stations": [
                    {"name": "Nowon"},
                    {"name": "Junggye"},
                    {"name": "Hagye"}
                  ]
                }
                """);

        List<Line> lines = JsonLoader.loadLines(directory);

        assertEquals(1, lines.size());
        assertEquals("Line 7", lines.get(0).name());
        assertFalse(lines.get(0).circular());
        assertEquals(List.of("Nowon", "Junggye", "Hagye"),
                lines.get(0).stations());
    }

    @Test
    void loadFacilitiesWithEmptyPlacesAndSource() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("facilities"));

        Files.writeString(directory.resolve("gongneung.json"), """
                {
                  "station": "Gongneung",
                  "updated": "2026-11",
                  "source": "Naver Map",
                  "facilities": {
                    "food": 5,
                    "cafe": 5,
                    "movie": 0,
                    "karaoke": 5,
                    "study": 5,
                    "walk": 3
                  },
                  "places": []
                }
                """);

        List<Facility> facilities = JsonLoader.loadFacilities(directory);

        assertEquals(1, facilities.size());
        assertEquals("Gongneung", facilities.get(0).station());
        assertEquals(5, facilities.get(0).scoreFor("food"));
        assertEquals(3, facilities.get(0).scoreFor("walk"));
        assertEquals(0, facilities.get(0).scoreFor("movie"));
        assertEquals(0, facilities.get(0).scoreFor("unknown"));
    }

    @Test
    void loadLinesWithMissingLineField() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("lines"));

        Files.writeString(directory.resolve("line3.json"), """
                {
                    "circular": false,
                    "stations": []
                }
                """);

        IOException exception = assertThrows(
                IOException.class,
                () -> JsonLoader.loadLines(directory));

        assertEquals("Missing field 'line' in line3.json",
                exception.getMessage());
    }

    @Test
    void loadFacilitiesWithMissingStationField() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("facilities"));

        Files.writeString(directory.resolve("invalid.json"), """
                {
                    "facilities": {}
                }
                """);

        IOException exception = assertThrows(
                IOException.class,
                () -> JsonLoader.loadFacilities(directory));

        assertEquals("Missing field 'station' in invalid.json",
                exception.getMessage());
    }

    @Test
    void loadFacilitiesWithMissingFacilitiesField() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("facilities"));

        Files.writeString(directory.resolve("gongneung.json"), """
                {
                    "station": "Gongneung"
                }
                """);

        IOException exception = assertThrows(
                IOException.class,
                () -> JsonLoader.loadFacilities(directory));

        assertEquals("Missing field 'facilities' in gongneung.json",
                exception.getMessage());
    }

    @Test
    void loadFacilitiesWithBrokenJson() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("facilities"));
        Files.writeString(directory.resolve("gangnam.json"), "{ \"station\": \"Gangnam\"");

        IOException exception = assertThrows(IOException.class,
                () -> JsonLoader.loadFacilities(directory));

        assertTrue(exception.getMessage().startsWith("Invalid JSON in gangnam.json: "),
                exception.getMessage());
    }

    @Test
    void loadLinesWithEmptyFile() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("lines"));
        Files.writeString(directory.resolve("line2.json"), "");

        IOException exception = assertThrows(IOException.class,
                () -> JsonLoader.loadLines(directory));

        assertEquals("Invalid JSON in line2.json: the file is empty",
                exception.getMessage());
    }

    @Test
    void loadLinesWithJsonArray() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("lines"));
        Files.writeString(directory.resolve("line2.json"), "[]");

        IOException exception = assertThrows(IOException.class,
                () -> JsonLoader.loadLines(directory));

        assertEquals("Invalid JSON in line2.json: the file must start with { and end with }",
                exception.getMessage());
    }
        @Test
    void loadsKoreanStationNames() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("lines"));

        Files.writeString(directory.resolve("line2.json"), """
                {
                    "line": "Line 2",
                    "circular": true,
                    "stations": [
                        {"name": "Gangnam", "ko": "강남"},
                        {"name": "Seongsu", "ko": "성수"},
                        {"name": "Euljiro 3(sam)-ga", "ko": "을지로3가"}
                    ]
                }
                """);

        Map<String, String> names = JsonLoader.loadKoreanNames(directory);

        assertEquals(3, names.size());
        assertEquals("강남", names.get("Gangnam"));
        assertEquals("성수", names.get("Seongsu"));
        assertEquals("을지로3가", names.get("Euljiro 3(sam)-ga"));
    }

    @Test
    void skipsMissingOrEmptyKoreanNames() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("lines"));

        Files.writeString(directory.resolve("line7.json"), """
                {
                    "line": "Line 7",
                    "circular": false,
                    "stations": [
                        {"name": "Nowon", "ko": "노원"},
                        {"name": "Junggye"},
                        {"name": "Hagye", "ko": null},
                        {"name": "Gongneung", "ko": ""},
                        {"name": "Taereung", "ko": "   "}
                    ]
                }
                """);

        Map<String, String> names = JsonLoader.loadKoreanNames(directory);

        assertEquals(Map.of("Nowon", "노원"), names);
    }

    @Test
    void loadsKoreanNamesFromMultipleFiles() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("lines"));

        Files.writeString(directory.resolve("line2.json"), """
                {
                    "line": "Line 2",
                    "circular": true,
                    "stations": [
                        {"name": "Gangnam", "ko": "강남"}
                    ]
                }
                """);

        Files.writeString(directory.resolve("line7.json"), """
                {
                    "line": "Line 7",
                    "circular": false,
                    "stations": [
                        {"name": "Nowon", "ko": "노원"}
                    ]
                }
                """);

        assertEquals(
                Map.of("Gangnam", "강남", "Nowon", "노원"),
                JsonLoader.loadKoreanNames(directory));
    }

    @Test
    void matchesKoreanNamesFromProjectData() throws IOException {
        Path directory = Path.of("data", "lines");

        List<Line> lines = JsonLoader.loadLines(directory);
        Map<String, String> names = JsonLoader.loadKoreanNames(directory);

        StationMatcher matcher = new StationMatcher(
                new SubwayGraph(lines), names);

        assertEquals("Gangnam", matcher.find("강남"));
        assertEquals("Gangnam", matcher.find("강남역"));
        assertEquals("Euljiro 3(sam)-ga", matcher.find("을지로3가"));
        assertEquals("Nowon", matcher.find("노원"));
    }
}
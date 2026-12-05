package com.meetro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Checks Korean search with the real files in data/,
 * so it stays true when someone adds or changes a line file.
 */
class KoreanSearchRealDataTest {

    private static final Path LINES = Path.of("data", "lines");
    private static final Path FACILITIES = Path.of("data", "facilities");

    @Test
    void everyStationIsFoundByItsKoreanName() throws IOException {
        SubwayGraph graph = new SubwayGraph(JsonLoader.loadLines(LINES));
        Map<String, String> koreanNames = JsonLoader.loadKoreanNames(LINES);
        StationMatcher matcher = new StationMatcher(graph, koreanNames);

        assertFalse(koreanNames.isEmpty());
        for (String station : graph.stations()) {
            String korean = koreanNames.get(station);
            assertFalse(korean == null || korean.isBlank(), "No Korean name for " + station);
            assertEquals(station, matcher.find(korean), korean);
            assertEquals(station, matcher.find(korean + "역"), korean + "역");
        }
    }

    @Test
    void koreanAndEnglishInputsGiveTheSameResults() throws IOException {
        MeetroService service = new MeetroService(
                new SubwayGraph(JsonLoader.loadLines(LINES)),
                JsonLoader.loadFacilities(FACILITIES),
                JsonLoader.loadKoreanNames(LINES));
        StationMatcher matcher = service.matcher();

        List<String> fromKorean = List.of(matcher.find("강남역"), matcher.find("홍대입구"));
        List<String> fromEnglish = List.of(matcher.find("gangnam"), matcher.find("hongik univ"));
        assertEquals(fromEnglish, fromKorean);

        for (TravelMode mode : TravelMode.values()) {
            assertEquals(
                    service.search(fromEnglish, "cafe", mode),
                    service.search(fromKorean, "cafe", mode),
                    mode.toString());
        }
    }
}

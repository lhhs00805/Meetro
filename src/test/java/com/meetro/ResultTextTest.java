package com.meetro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ResultTextTest {

    // Map: A - B - C - D - E. Facilities: B (cafe 5), C (cafe 3), D (cafe 1).
    private final MeetroService service = new MeetroService(
            new SubwayGraph(List.of(new Line("Test", false, List.of("A", "B", "C", "D", "E")))),
            List.of(new Facility("B", Map.of("cafe", 5)),
                    new Facility("C", Map.of("cafe", 3)),
                    new Facility("D", Map.of("cafe", 1))));

    @Test
    void formatsTheResultsTheSameWayForConsoleAndGui() {
        List<String> lines = ResultText.results(
                service.search(List.of("A", "E"), "cafe", TravelMode.LONGEST), "cafe");

        assertEquals("===== Recommended stations for Cafe =====", lines.get(0));
        assertTrue(lines.get(2).startsWith("1. C  (score "), lines.toString());
        assertEquals("   Person 1 (A): 2 stops, about 4 min", lines.get(3));
        assertEquals("   Person 2 (E): 2 stops, about 4 min", lines.get(4));
        assertEquals("   Cafe score: 3 / 5", lines.get(5));
    }

    @Test
    void showsWhyAStationGotItsFacilityScore() {
        MeetroService withPlaces = new MeetroService(
                new SubwayGraph(List.of(new Line("Test", false, List.of("A", "B", "C")))),
                List.of(new Facility("B", Map.of("walk", 5),
                        List.of(new Place("노고산공원", "walk", "big", 3), new Place("경의선숲길", "walk", "trail", 2),
                                new Place("와우공원", "walk", "small", 1)), Map.of())));
        List<String> lines = ResultText.results(
                withPlaces.search(List.of("A", "C"), "walk", TravelMode.LONGEST), "walk");

        assertEquals("   Walk score: 5 / 5", lines.get(5));
        assertEquals("   Why this score: 노고산공원 +3, 경의선숲길 +2, 1 small park +1 (6 points, max 5)", lines.get(6));
    }

    @Test
    void noWhyLineWhenTheDataHasNoPlaces() {
        List<String> lines = ResultText.results(
                service.search(List.of("A", "E"), "cafe", TravelMode.LONGEST), "cafe");
        assertTrue(lines.stream().noneMatch(line -> line.contains("Why this score")), lines.toString());
    }

    @Test
    void noResultMessageNamesThePurpose() {
        assertEquals("No station has a place for \"karaoke\" that everyone can reach. "
                + "Try another purpose.", ResultText.noResult("karaoke"));
    }

    @Test
    void unknownStationShowsSuggestions() {
        assertEquals("Unknown station: \"hongik\". Did you mean: Hongik Univ.?",
                ResultText.unknownStation("hongik", List.of("Hongik Univ.")));
        assertEquals("Unknown station: \"zzz\".",
                ResultText.unknownStation(" zzz ", List.of()));
    }

    @Test
    void koreanInputShowsSuggestions() {
        assertEquals("Unknown station: \"홍익\". Did you mean: Hongik Univ.?",
                ResultText.unknownStation("홍익", List.of("Hongik Univ.")));
        assertEquals("Unknown station: \"없는역\".",
                ResultText.unknownStation("없는역", List.of()));
    }

    @Test
    void saysOneStopForOneStop() {
        List<String> lines = ResultText.results(
                service.search(List.of("A", "C"), "cafe", TravelMode.LONGEST), "cafe");

        // B is 1 stop from both A and C
        assertEquals("1. B  (score 100)", lines.get(2));
        assertEquals("   Person 1 (A): 1 stop, about 2 min", lines.get(3));
        assertEquals("   Person 2 (C): 1 stop, about 2 min", lines.get(4));
    }
}

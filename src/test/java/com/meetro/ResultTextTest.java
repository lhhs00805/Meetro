package com.meetro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
    void koreanInputAsksForEnglish() {
        assertEquals("Unknown station: \"홍익\". Please enter station names in English for now.",
                ResultText.unknownStation("홍익", List.of()));
        assertTrue(ResultText.containsKorean("건대입구"));
        assertTrue(ResultText.containsKorean("ㄱㄷ"));
        assertFalse(ResultText.containsKorean("Konkuk Univ."));
    }
}

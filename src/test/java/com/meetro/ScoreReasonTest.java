package com.meetro;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ScoreReasonTest {

    private static Place park(String name, String size, int points) {
        return new Place(name, "walk", size, points);
    }

    @Test
    void walkShowsBigParksAndTrailsByNameAndSmallParksAsANumber() {
        ScoreReason reason = ScoreReason.of(List.of(
                park("어린이대공원", "big", 3), park("마들근린공원", "small", 1), park("노해근린공원", "small", 0)),
                null, 4, "walk");
        assertEquals("어린이대공원 +3, 2 small parks +1", reason.text());
        assertFalse(reason.capped());
    }

    @Test
    void pointsOverFiveSayTheScoreIsCapped() {
        ScoreReason reason = ScoreReason.of(List.of(
                park("노고산공원", "big", 3), park("경의선숲길", "trail", 2), park("와우공원", "small", 1)),
                null, 5, "walk");
        assertTrue(reason.capped());
        assertEquals("노고산공원 +3, 경의선숲길 +2, 1 small park +1 (6 points, max 5)", reason.text());
    }

    @Test
    void aSecondBigParkWithNoPointsIsShownNextToTheFirst() {
        // each kind counts once, so the second big park has 0 points; the Han River park has its own 3
        ScoreReason reason = ScoreReason.of(List.of(
                park("서울숲", "big", 3), park("응봉공원", "big", 0), park("뚝섬한강공원", "big", 3)),
                null, 5, "walk");
        assertEquals("서울숲, 응봉공원 +3, 뚝섬한강공원 +3 (6 points, max 5)", reason.text());
    }

    @Test
    void aBigParkAndAHanRiverParkAreShownSeparately() {
        ScoreReason reason = ScoreReason.of(List.of(
                park("올림픽공원", "big", 3), park("잠실한강공원", "big", 3), park("A", "small", 1)),
                null, 5, "walk");
        assertEquals("올림픽공원 +3, 잠실한강공원 +3, 1 small park +1 (7 points, max 5)", reason.text());
    }

    @Test
    void moviesShowEveryCinemaByName() {
        ScoreReason reason = ScoreReason.of(List.of(
                new Place("강남비디오소극장", "movie", "small", 1), new Place("CGV 강남", "movie", "big", 3)),
                null, 4, "movie");
        assertEquals("CGV 강남 +3, 강남비디오소극장 +1", reason.text());
        assertEquals(List.of(new ScoreReason.Part("CGV 강남", 3), new ScoreReason.Part("강남비디오소극장", 1)),
                reason.parts());
    }

    @Test
    void placesWithoutPointsAreShownByNameOnly() {
        ScoreReason reason = ScoreReason.of(List.of(new Place("Example Café", "cafe")), null, 3, "cafe");
        assertEquals("Example Café", reason.text());
    }

    @Test
    void aCountSaysHowTheScoreComparesWithOurStations() {
        // store scores compare our stations, so 242 restaurants can still be a 1 (#20)
        assertEquals("242 restaurants within 700m (fewer than most of our stations)",
                ScoreReason.of(List.of(), 242, 1, "food").text());
        assertEquals("144 cafés within 700m (about the middle of our stations)",
                ScoreReason.of(List.of(), 144, 3, "cafe").text());
        assertEquals("1559 restaurants within 700m (more than most of our stations)",
                ScoreReason.of(List.of(), 1559, 5, "food").text());
    }

    @Test
    void aCountWithScoreZeroHasNoComparison() {
        assertEquals("0 study cafés within 700m", ScoreReason.of(List.of(), 0, 0, "study").text());
    }

    @Test
    void nothingToExplainIsEmpty() {
        ScoreReason reason = new Facility("B", Map.of("cafe", 5)).reasonFor("cafe");
        assertTrue(reason.isEmpty());
        assertEquals("", reason.text());
    }

    @Test
    void facilityGivesTheReasonForOnePurposeOnly() {
        Facility facility = new Facility("Ttukseom", Map.of("walk", 3, "movie", 0),
                List.of(park("서울숲", "big", 3), new Place("CGV 왕십리", "movie", "big", 3)), Map.of());
        assertEquals(List.of(park("서울숲", "big", 3)), facility.placesFor("walk"));
        assertEquals("서울숲 +3", facility.reasonFor("walk").text());
    }
}

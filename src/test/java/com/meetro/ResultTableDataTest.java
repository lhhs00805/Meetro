package com.meetro;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResultTableDataTest {

    private StationResult firstResult() {
        return new StationResult(
                1, "Gunja", 100, 5,
                List.of(
                        new StationResult.Trip("Gangnam", 12, 24),
                        new StationResult.Trip("Nowon", 12, 24)
                ));
    }

    private StationResult secondResult() {
        return new StationResult(
                2, "Children's Grand Park", 96, 5,
                List.of(
                        new StationResult.Trip("Gangnam", 11, 22),
                        new StationResult.Trip("Nowon", 13, 26)
                ));
    }

    private StationResult thirdResult() {
        return new StationResult(
                3, "Konkuk Univ.", 92, 4,
                List.of(
                        new StationResult.Trip("Gangnam", 10, 20),
                        new StationResult.Trip("Nowon", 14, 28)
                ));
    }

    @Test
    void displaysThreeStationsInRankOrder() {
        ResultTableData data = ResultTableData.from(
                List.of(firstResult(), secondResult(), thirdResult()),
                "cafe");

        assertEquals(List.of(
                "Station",
                "1. Gunja",
                "2. Children's Grand Park",
                "3. Konkuk Univ."
        ), data.columns());
    }

    @Test
    void displaysCorrectOverallAndFacilityScores() {
        ResultTableData data = ResultTableData.from(
                List.of(firstResult(), secondResult(), thirdResult()),
                "cafe");

        assertEquals(List.of(
                "Overall score",
                "100 / 100", "96 / 100", "92 / 100"
        ), data.rows().get(0));

        assertEquals(List.of(
                "Cafe score",
                "5 / 5", "5 / 5", "4 / 5"
        ), data.rows().get(1));
    }

    @Test
    void displaysTripsInPersonOrder() {
        ResultTableData data = ResultTableData.from(
                List.of(firstResult(), secondResult()),
                "cafe");

        assertEquals(List.of(
                "Person 1 (Gangnam)",
                "12 stops, about 24 min",
                "11 stops, about 22 min"
        ), data.rows().get(3));

        assertEquals(List.of(
                "Person 2 (Nowon)",
                "12 stops, about 24 min",
                "13 stops, about 26 min"
        ), data.rows().get(4));
    }

    @Test
    void supportsOneRecommendedStation() {
        ResultTableData data = ResultTableData.from(
                List.of(firstResult()), "cafe");

        assertEquals(2, data.columns().size());
        assertEquals(5, data.rows().size());

        for (List<String> row : data.rows()) {
            assertEquals(2, row.size());
        }
    }

    @Test
    void supportsTwoRecommendedStations() {
        ResultTableData data = ResultTableData.from(
                List.of(firstResult(), secondResult()), "cafe");

        assertEquals(3, data.columns().size());

        for (List<String> row : data.rows()) {
            assertEquals(3, row.size());
        }
    }

    @Test
    void supportsGroupsOfTwoToSixPeople() {
        for (int people = 2; people <= 6; people++) {
            List<StationResult.Trip> trips = new ArrayList<>();

            for (int i = 0; i < people; i++) {
                trips.add(new StationResult.Trip(
                        "Start " + (i + 1), i, i * 2));
            }

            StationResult result = new StationResult(
                    1, "Gunja", 100, 5, trips);

            ResultTableData data = ResultTableData.from(
                    List.of(result), "cafe");

            assertEquals(3 + people, data.rows().size());

            for (int i = 0; i < people; i++) {
                assertEquals(
                        "Person " + (i + 1)
                                + " (Start " + (i + 1) + ")",
                        data.rows().get(3 + i).get(0));
            }
        }
    }

    @Test
    void handlesEmptyRecommendations() {
        ResultTableData data = ResultTableData.from(
                List.of(), "cafe");

        assertEquals(List.of("Station"), data.columns());
        assertTrue(data.rows().isEmpty());
    }

    @Test
    void formatsSingularAndPluralStopsCorrectly() {
        StationResult result = new StationResult(
                1, "Gunja", 100, 5,
                List.of(
                        new StationResult.Trip("Gunja", 0, 0),
                        new StationResult.Trip("Nearby", 1, 2),
                        new StationResult.Trip("Another", 2, 4)
                ));

        ResultTableData data = ResultTableData.from(
                List.of(result), "cafe");

        assertEquals("0 stops, about 0 min",
                data.rows().get(3).get(1));

        assertEquals("1 stop, about 2 min",
                data.rows().get(4).get(1));

        assertEquals("2 stops, about 4 min",
                data.rows().get(5).get(1));
    }

    @Test
    void displaysPlaceholderWhenScoreReasonIsUnavailable() {
        ResultTableData data = ResultTableData.from(
                List.of(firstResult(), secondResult()), "cafe");

        assertEquals(List.of(
                "Why this score?", "—", "—"
        ), data.rows().get(2));
    }
        @Test
    void displaysStoreCountReason() {
        ScoreReason reason = ScoreReason.of(
                List.of(), 144, 3, "cafe");

        StationResult result = new StationResult(
                1, "Gunja", 100, 3,
                firstResult().trips(), reason);

        ResultTableData data = ResultTableData.from(
                List.of(result), "cafe");

        assertEquals(
                "144 cafés within 700m (about the middle of our stations)",
                data.rows().get(2).get(1));
    }

    @Test
    void displaysMovieReasonWithScoreCap() {
        ScoreReason reason = new ScoreReason(
                List.of(
                        new ScoreReason.Part("Cinema A", 3),
                        new ScoreReason.Part("Cinema B", 3)
                ),
                6, 5, null, "movie");

        StationResult result = new StationResult(
                1, "Gunja", 100, 5,
                firstResult().trips(), reason);

        ResultTableData data = ResultTableData.from(
                List.of(result), "movie");

        assertEquals(
                "Cinema A +3, Cinema B +3 (6 points, max 5)",
                data.rows().get(2).get(1));
    }

    @Test
    void displaysWalkReasonAndMissingReasonTogether() {
        ScoreReason reason = new ScoreReason(
                List.of(
                        new ScoreReason.Part("보라매공원", 3),
                        new ScoreReason.Part("1 small park", 1)
                ),
                4, 4, null, "walk");

        StationResult result = new StationResult(
                1, "Gunja", 100, 4,
                firstResult().trips(), reason);

        ResultTableData data = ResultTableData.from(
                List.of(result, secondResult()), "walk");

        assertEquals(List.of(
                "Why this score?",
                "보라매공원 +3, 1 small park +1",
                "—"
        ), data.rows().get(2));
    }

    @Test
    void distinguishesZeroCountFromMissingReason() {
        ScoreReason reason = ScoreReason.of(
                List.of(), 0, 0, "study");

        StationResult result = new StationResult(
                1, "Gunja", 100, 0,
                firstResult().trips(), reason);

        ResultTableData data = ResultTableData.from(
                List.of(result), "study");

        assertEquals(
                "0 study cafés within 700m",
                data.rows().get(2).get(1));
    }
}
package com.meetro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Uses small fake data, so the tests do not change when the real data in data/ changes.
 * Map: A - B - C - D - E. Facilities: B (cafe 5, movie 0), C (cafe 3, movie 4), D (cafe 1).
 */
class MeetroServiceTest {

    private final MeetroService service = new MeetroService(
            new SubwayGraph(List.of(new Line("Test", false, List.of("A", "B", "C", "D", "E")))),
            List.of(new Facility("B", Map.of("cafe", 5, "movie", 0)),
                    new Facility("C", Map.of("cafe", 3, "movie", 4)),
                    new Facility("D", Map.of("cafe", 1))));

    @Test
    void buildsResultsWithStopsMinutesAndFacilityScore() {
        List<StationResult> results = service.search(List.of("A", "E"), "cafe", TravelMode.LONGEST);

        StationResult first = results.get(0);
        assertEquals(1, first.rank());
        assertEquals("C", first.station());
        assertEquals(3, first.facilityScore());
        assertEquals(new StationResult.Trip("A", 2, 4), first.trips().get(0));
        assertEquals(new StationResult.Trip("E", 2, 4), first.trips().get(1));
    }

    @Test
    void eachResultCarriesTheReasonForItsFacilityScore() {
        MeetroService withPlaces = new MeetroService(
                new SubwayGraph(List.of(new Line("Test", false, List.of("A", "B", "C")))),
                List.of(new Facility("B", Map.of("movie", 3), List.of(new Place("CGV 강남", "movie", "big", 3)), Map.of())));

        StationResult result = withPlaces.search(List.of("A", "C"), "movie", TravelMode.LONGEST).get(0);

        assertEquals("CGV 강남 +3", result.reason().text());
    }

    @Test
    void returnsFewerThanThreeWhenOnlySomeStationsFit() {
        // movie: B has 0 and D has no movie data
        List<StationResult> results = service.search(List.of("A", "E"), "movie", TravelMode.LONGEST);

        assertEquals(1, results.size());
        assertEquals("C", results.get(0).station());
    }

    @Test
    void returnsAnEmptyListWhenNoStationFits() {
        assertTrue(service.search(List.of("A", "E"), "karaoke", TravelMode.LONGEST).isEmpty());
    }

    @Test
    void notesTellHowManyStationsCanBeRecommended() {
        assertEquals(5, service.totalStations());
        assertEquals(3, service.stationsWithFacilities());
        assertTrue(service.notes().get(2).contains("3 of 5"));
    }

    @Test
    void noCoverageNoteWhenEveryStationHasFacilityData() {
        MeetroService full = new MeetroService(
                new SubwayGraph(List.of(new Line("Test", false, List.of("A", "B")))),
                List.of(new Facility("A", Map.of("cafe", 1)), new Facility("B", Map.of("cafe", 2))));

        assertTrue(full.allStationsHaveFacilities());
        assertEquals(2, full.notes().size());
        assertTrue(full.notes().stream().noneMatch(note -> note.contains("facility data")), full.notes().toString());
    }
}

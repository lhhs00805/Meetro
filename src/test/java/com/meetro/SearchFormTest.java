package com.meetro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class SearchFormTest {

    private final MeetroService service = new MeetroService(
            new SubwayGraph(List.of(
                    new Line("Test", false,
                            List.of("A", "B", "C", "D", "E")))),
            List.of(
                    new Facility("B", Map.of("cafe", 5)),
                    new Facility("C", Map.of("cafe", 3)),
                    new Facility("D", Map.of("cafe", 1))),
            Map.of("A", "강남", "E", "성수"));

    private final SearchForm form = new SearchForm(service.matcher());

    @Test
    void acceptsValidInput() {
        var result = form.validate(
                List.of("a", " e "), "Cafe", TravelMode.LONGEST);

        assertTrue(result.isValid());
        assertEquals(List.of("A", "E"), result.starts());
        assertEquals("cafe", result.purpose());
        assertEquals(TravelMode.LONGEST, result.mode());
    }

    @Test
    void rejectsUnknownStation() {
        var result = form.validate(
                List.of("A", "Unknown"), "cafe", TravelMode.LONGEST);

        assertFalse(result.isValid());
        assertTrue(result.errors().get(0).contains("Unknown station"));
    }

    @Test
    void rejectsEmptyStation() {
        var result = form.validate(
                List.of("A", "   "), "cafe", TravelMode.LONGEST);

        assertFalse(result.isValid());
        assertTrue(result.errors().get(0)
                .contains("Person 2: Please enter a station name."));
    }

    @Test
    void rejectsInvalidNumberOfPeople() {
        assertFalse(form.validate(
                List.of("A"), "cafe", TravelMode.LONGEST).isValid());

        assertFalse(form.validate(
                List.of("A", "B", "C", "D", "E", "A", "B"),
                "cafe", TravelMode.LONGEST).isValid());
    }

    @Test
    void rejectsInvalidPurpose() {
        var result = form.validate(
                List.of("A", "E"), "shopping", TravelMode.LONGEST);

        assertFalse(result.isValid());
        assertTrue(result.errors().contains(
                "Please select a valid purpose."));
    }

    @Test
    void rejectsMissingTravelMode() {
        var result = form.validate(
                List.of("A", "E"), "cafe", null);

        assertFalse(result.isValid());
        assertTrue(result.errors().contains(
                "Please select a travel mode."));
    }

    @Test
    void suggestsStationsForPartialNames() {
        StationMatcher matcher = new StationMatcher(
                new SubwayGraph(List.of(
                        new Line("Test", false,
                                List.of("Hongik Univ.", "Gangnam")))));

        SearchForm searchForm = new SearchForm(matcher);

        var result = searchForm.validate(
                List.of("hongik", "Gangnam"),
                "cafe", TravelMode.LONGEST);

        assertFalse(result.isValid());
        assertTrue(result.errors().get(0)
                .contains("Did you mean: Hongik Univ.?"));
    }

        @Test
    void acceptsKoreanStationNames() {
        var result = form.validate(
                List.of("강남역", "성수"), "cafe", TravelMode.LONGEST);

        assertTrue(result.isValid());
        assertEquals(List.of("A", "E"), result.starts());
    }

    @Test
    void acceptsMixedEnglishAndKoreanNames() {
        var result = form.validate(
                List.of("강남", "E"), "cafe", TravelMode.LONGEST);

        assertTrue(result.isValid());
        assertEquals(List.of("A", "E"), result.starts());
    }

    @Test
    void rejectsUnknownKoreanStation() {
        var result = form.validate(
                List.of("없는역", "E"), "cafe", TravelMode.LONGEST);

        assertFalse(result.isValid());
        assertTrue(result.errors().get(0)
                .contains("Unknown station: \"없는역\"."));
    }

    @Test
    void producesSameResultsAsDirectServiceSearch() {
        for (TravelMode mode : List.of(
                TravelMode.LONGEST, TravelMode.TOTAL)) {

            var input = form.validate(
                    List.of("a", "e"), "Cafe", mode);

            assertTrue(input.isValid());

            assertEquals(
                    service.search(List.of("A", "E"), "cafe", mode),
                    service.search(
                            input.starts(),
                            input.purpose(),
                            input.mode()));
        }
    }
}

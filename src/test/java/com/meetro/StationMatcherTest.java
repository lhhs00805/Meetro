package com.meetro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;

import org.junit.jupiter.api.Test;

class StationMatcherTest {

    private final StationMatcher matcher = new StationMatcher(new SubwayGraph(List.of(
            new Line("Test", false,
                    List.of("Hongik Univ.", "Children's Grand Park", "Euljiro 3(sam)-ga", "Gangnam")))));

    @Test
    void findsAStationIgnoringCase() {
        assertEquals("Gangnam", matcher.find("gangnam"));
        assertEquals("Gangnam", matcher.find("  GANGNAM "));
    }

    @Test
    void findsAStationIgnoringSpacesAndSymbols() {
        assertEquals("Hongik Univ.", matcher.find("hongik univ"));
        assertEquals("Children's Grand Park", matcher.find("childrens grand park"));
        assertEquals("Euljiro 3(sam)-ga", matcher.find("euljiro 3 sam ga"));
    }

    @Test
    void findsAStationWithoutThePartInParentheses() {
        assertEquals("Euljiro 3(sam)-ga", matcher.find("Euljiro 3-ga"));
        assertEquals("Euljiro 3(sam)-ga", matcher.find("euljiro 3ga"));
        assertEquals(List.of("Euljiro 3(sam)-ga"), matcher.suggest("euljiro 3"));
    }

    @Test
    void returnsNullForUnknownOrEmptyText() {
        assertNull(matcher.find("Seoul Station"));
        assertNull(matcher.find("   "));
    }

    @Test
    void suggestsStationsForAPartialName() {
        assertEquals(List.of("Hongik Univ."), matcher.suggest("hongik"));
        assertEquals(List.of(), matcher.suggest("zzz"));
    }

    @Test
    void listsAllStationsSorted() {
        assertEquals(List.of("Children's Grand Park", "Euljiro 3(sam)-ga", "Gangnam", "Hongik Univ."),
                matcher.allStations());
    }
}

package com.meetro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class StationMatcherTest {

        private final StationMatcher matcher = new StationMatcher(
            new SubwayGraph(List.of(
                    new Line("Test", false,
                            List.of("Hongik Univ.", "Children's Grand Park",
                                    "Euljiro 3(sam)-ga", "Gangnam")))),
            Map.of(
                    "Hongik Univ.", "홍대입구",
                    "Children's Grand Park", "어린이대공원",
                    "Euljiro 3(sam)-ga", "을지로3가",
                    "Gangnam", "강남"));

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
        @Test
    void findsKoreanStationNames() {
        assertEquals("Gangnam", matcher.find("강남"));
        assertEquals("Hongik Univ.", matcher.find("홍대입구"));
        assertEquals("Children's Grand Park", matcher.find("어린이대공원"));
    }

    @Test
    void findsKoreanNamesWithStationSuffix() {
        assertEquals("Gangnam", matcher.find("강남역"));
        assertEquals("Hongik Univ.", matcher.find("홍대입구역"));
    }

    @Test
    void findsKoreanNamesContainingNumbers() {
        assertEquals("Euljiro 3(sam)-ga", matcher.find("을지로3가"));
        assertEquals("Euljiro 3(sam)-ga", matcher.find("을지로3가역"));
    }

    @Test
    void findsKoreanNamesIgnoringSpaces() {
        assertEquals("Gangnam", matcher.find("  강남 역  "));
        assertEquals("Euljiro 3(sam)-ga", matcher.find("을지로 3가"));
    }

    @Test
    void suggestsStationsForPartialKoreanNames() {
        assertEquals(List.of("Euljiro 3(sam)-ga"), matcher.suggest("을지로"));
        assertEquals(List.of("Hongik Univ."), matcher.suggest("홍대"));
    }

    @Test
    void returnsNullForUnknownKoreanNames() {
        assertNull(matcher.find("없는역"));
        assertNull(matcher.find("을지로9가"));
        assertEquals(List.of(), matcher.suggest("없는역"));
    }
}

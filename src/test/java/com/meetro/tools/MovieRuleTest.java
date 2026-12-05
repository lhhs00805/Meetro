package com.meetro.tools;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MovieRuleTest {

    private static final MovieRule RULE = new MovieRule(List.of("CGV", "롯데시네마", "메가박스", "CINE Q"), 3, 1);

    @Test
    void multiplexesAreFoundByBrandWithSpacesIgnored() {
        assertTrue(RULE.isMultiplex("CGV피카디리1958"));
        assertTrue(RULE.isMultiplex("메가박스중앙(주) 강남"));
        assertTrue(RULE.isMultiplex("롯데컬처웍스(주)롯데시네마"));
        assertTrue(RULE.isMultiplex("CINE Q 신도림점"));
        assertFalse(RULE.isMultiplex("씨큐엔(CQN)명동"));
        assertFalse(RULE.isMultiplex("KU시네마테크"));
    }

    @Test
    void oneMultiplexIsThreeAndOtherCinemasAreOneEach() {
        assertEquals(0, RULE.score(List.of()));
        assertEquals(1, RULE.score(List.of("KU시네마테크")));
        assertEquals(3, RULE.score(List.of("CGV 강남")));
        assertEquals(4, RULE.score(List.of("CGV 강남", "강남비디오소극장")));
    }

    @Test
    void scoreIsAtMostFive() {
        assertEquals(5, RULE.score(List.of("CGV 강남", "메가박스 씨티(강남대로)")));
    }
}

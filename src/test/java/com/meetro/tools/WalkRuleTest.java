package com.meetro.tools;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class WalkRuleTest {

    private static final WalkRule RULE = new WalkRule(200_000, 3, 3, 2, 1, List.of("불암산", "초안산"));
    private static final double BIG = 500_000, SMALL = 30_000, TRAIL = 0;

    /** A result with parks given as name, area, name, area, ... */
    private static WalkResult parks(boolean hanRiver, Object... nameAndArea) {
        List<String> names = new ArrayList<>();
        Map<String, Double> areas = new HashMap<>();
        for (int i = 0; i < nameAndArea.length; i += 2) {
            names.add((String) nameAndArea[i]);
            areas.put((String) nameAndArea[i], (Double) nameAndArea[i + 1]);
        }
        return new WalkResult(names, hanRiver, areas, hanRiver ? List.of("뚝섬한강공원") : List.of());
    }

    @Test
    void manySmallParksCountLikeOne() {
        assertEquals(1, RULE.score(parks(false, "A", SMALL, "B", SMALL, "C", SMALL, "D", SMALL, "E", SMALL)));
    }

    @Test
    void eachKindHasItsOwnPoints() {
        assertEquals(0, RULE.score(parks(false)));
        assertEquals(2, RULE.score(parks(false, "숲길", TRAIL)));
        assertEquals(3, RULE.score(parks(false, "어린이대공원", BIG)));
        assertEquals(3, RULE.score(parks(true)));
    }

    @Test
    void kindsAreAddedUpToAtMostFive() {
        assertEquals(3, RULE.score(parks(false, "숲길", TRAIL, "A", SMALL)));
        assertEquals(4, RULE.score(parks(false, "서울숲", BIG, "A", SMALL)));
        assertEquals(5, RULE.score(parks(false, "노고산공원", BIG, "경의선숲길", TRAIL)));
        assertEquals(5, RULE.score(parks(true, "서울숲", BIG)));   // 3 + 3, but at most 5
    }

    @Test
    void twoVeryBigParksCountAsOneKind() {
        assertEquals(3, RULE.score(parks(false, "서울숲", BIG, "어린이대공원", BIG)));
    }

    @Test
    void parkAtTheMinimumAreaIsBig() {
        assertEquals("big", RULE.sizeOf(200_000));
        assertEquals("small", RULE.sizeOf(199_999));
        assertEquals("trail", RULE.sizeOf(0));
    }

    @Test
    void mountainsAreNotCounted() {
        assertTrue(RULE.isExcluded("불암산<시공원>"));
        assertTrue(RULE.isExcluded("초안산근린공원"));
        assertFalse(RULE.isExcluded("어린이대공원"));
        assertEquals(1, RULE.score(parks(false, "불암산<시공원>", BIG, "A", SMALL)));
    }
}

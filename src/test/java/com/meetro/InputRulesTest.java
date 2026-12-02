package com.meetro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Set;

import org.junit.jupiter.api.Test;

class InputRulesTest {

    @Test
    void acceptsTwoToSixPeople() {
        assertEquals(2, InputRules.parsePeople("2"));
        assertEquals(6, InputRules.parsePeople(" 6 "));
    }

    @Test
    void rejectsTooFewTooManyOrTextForPeople() {
        assertNull(InputRules.parsePeople("1"));
        assertNull(InputRules.parsePeople("7"));
        assertNull(InputRules.parsePeople("abc"));
        assertNull(InputRules.parsePeople(""));
    }

    @Test
    void purposeCanBeANumberOrAName() {
        assertEquals("food", InputRules.parsePurpose("1"));
        assertEquals("walk", InputRules.parsePurpose("6"));
        assertEquals("cafe", InputRules.parsePurpose("Cafe"));
        assertEquals("movie", InputRules.parsePurpose(" MOVIE "));
    }

    @Test
    void rejectsUnknownPurpose() {
        assertNull(InputRules.parsePurpose("0"));
        assertNull(InputRules.parsePurpose("7"));
        assertNull(InputRules.parsePurpose("shopping"));
    }

    @Test
    void purposesMatchTheRecommender() {
        // The menu (InputRules) and the Recommender must know the same purposes
        assertEquals(Recommender.PURPOSES, Set.copyOf(InputRules.PURPOSES));
    }

    @Test
    void travelModeDefaultsToLongest() {
        assertEquals(TravelMode.LONGEST, InputRules.parseTravelMode(""));
        assertEquals(TravelMode.LONGEST, InputRules.parseTravelMode("1"));
        assertEquals(TravelMode.TOTAL, InputRules.parseTravelMode("2"));
        assertNull(InputRules.parseTravelMode("3"));
    }
}

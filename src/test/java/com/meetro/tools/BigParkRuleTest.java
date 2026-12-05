package com.meetro.tools;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class BigParkRuleTest {

    @Test
    void aParkAtTheMinimumAreaIsBigAndATrailIsNot() {
        BigParkRule rule = new BigParkRule(200_000, 2);
        assertTrue(rule.isBig(200_000));
        assertFalse(rule.isBig(199_999));
        assertFalse(rule.isBig(0));
    }

    @Test
    void ruleNeedsAPositiveAreaAndAWeightOfAtLeastOne() {
        assertThrows(IllegalArgumentException.class, () -> new BigParkRule(0, 2));
        assertThrows(IllegalArgumentException.class, () -> new BigParkRule(200_000, 0));
    }

    @Test
    void stopsWhenTheRuleIsNotChosenYet(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("score-ranges.json");
        assertThrows(IllegalStateException.class, () -> BigParkRule.load(file));
        Files.writeString(file, "{ \"walk\": [1, 2, 3, 4, 5] }");
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> BigParkRule.load(file));
        assertTrue(e.getMessage().contains("walkBigPark"), e.getMessage());
    }

    @Test
    void loadsTheRule(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("score-ranges.json");
        Files.writeString(file, "{ \"walkBigPark\": { \"minArea\": 200000, \"weight\": 2 } }");
        assertEquals(new BigParkRule(200_000, 2), BigParkRule.load(file));
    }
}

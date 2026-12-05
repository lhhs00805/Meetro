package com.meetro.tools;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ScoreRangesTest {

    private final ScoreRanges ranges = new ScoreRanges(List.of(1, 2, 4, 7, 11));

    @Test
    void scoreIsHowManyMinimumsTheCountReaches() {
        assertEquals(0, ranges.score(0));
        assertEquals(1, ranges.score(1));
        assertEquals(2, ranges.score(3));
        assertEquals(3, ranges.score(4));
        assertEquals(4, ranges.score(10));
        assertEquals(5, ranges.score(11));
        assertEquals(5, ranges.score(100));
    }

    @Test
    void rangesMustBeFiveNumbersGoingUpFromAtLeastOne() {
        assertThrows(IllegalArgumentException.class, () -> new ScoreRanges(List.of(1, 2, 3, 4)));
        assertThrows(IllegalArgumentException.class, () -> new ScoreRanges(List.of(1, 2, 2, 4, 5)));
        assertThrows(IllegalArgumentException.class, () -> new ScoreRanges(List.of(0, 1, 2, 3, 4)));
    }

    @Test
    void stopsWhenTheFileIsMissing(@TempDir Path dir) {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> ScoreRanges.load(dir.resolve("score-ranges.json"), List.of("movie")));
        assertTrue(e.getMessage().contains("#20"), e.getMessage());
    }

    @Test
    void stopsWhenAPurposeIsMissing(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("score-ranges.json");
        Files.writeString(file, "{ \"movie\": [1, 2, 3, 4, 6] }");
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> ScoreRanges.load(file, List.of("movie", "walk")));
        assertTrue(e.getMessage().contains("walk"), e.getMessage());
    }

    @Test
    void loadsTheRangesForEachPurpose(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("score-ranges.json");
        Files.writeString(file, "{ \"movie\": [1, 2, 3, 4, 6], \"walk\": [1, 2, 3, 5, 7] }");
        Map<String, ScoreRanges> loaded = ScoreRanges.load(file, List.of("movie", "walk"));
        assertEquals(5, loaded.get("movie").score(6));
        assertEquals(3, loaded.get("walk").score(4));
    }
}

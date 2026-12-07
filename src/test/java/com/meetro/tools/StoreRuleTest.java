package com.meetro.tools;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StoreRuleTest {

    private static StoreRule rule() throws IOException {
        return StoreRule.load(Path.of("data", "sources", "score-rules.json"));
    }

    @Test
    void zeroPlacesIsZero() throws IOException {
        assertEquals(0, rule().score("study", 0));
    }

    @Test
    void foodScoresAtTheBorders() throws IOException {
        // food: [1, 350, 550, 700, 900]
        StoreRule rule = rule();
        assertEquals(1, rule.score("food", 349));
        assertEquals(2, rule.score("food", 350));
        assertEquals(4, rule.score("food", 899));
        assertEquals(5, rule.score("food", 900));
        assertEquals(5, rule.score("food", 1779));
    }

    @Test
    void jamsillaruFromTheReport() throws IOException {
        // Jamsillaru in the #20 report: food 242, cafe 58, karaoke 1, study 3
        StoreRule rule = rule();
        assertEquals(1, rule.score("food", 242));
        assertEquals(1, rule.score("cafe", 58));
        assertEquals(1, rule.score("karaoke", 1));
        assertEquals(2, rule.score("study", 3));
    }

    @Test
    void scoresUseTheStoreCounterRules() throws IOException {
        List<Store> stores = List.of(
                new Store("김밥천국", "I2", "I201", "I20101"),
                new Store("스타벅스", "I2", "I212", "I21201"),
                new Store("코인노래방", "R1", "R104", "R10407"));
        Map<String, Integer> counts = StoreWriter.counts(stores);
        assertEquals(Map.of("food", 1, "cafe", 1, "karaoke", 1, "study", 0), counts);
        assertEquals(Map.of("food", 1, "cafe", 1, "karaoke", 1, "study", 0),
                StoreWriter.scores(counts, rule()));
    }

    @Test
    void unknownPurposeThrows() {
        assertThrows(IllegalArgumentException.class, () -> rule().score("caffe", 10));
    }

    @Test
    void stopsWhenTheRangesAreMissing(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("score-rules.json");
        Files.writeString(file, "{ \"movie\": {}, \"walk\": {} }");
        assertThrows(IllegalStateException.class, () -> StoreRule.load(file));
    }

    @Test
    void stopsWhenARangeDoesNotGoUp(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("score-rules.json");
        Files.writeString(file, "{ \"stores\": { \"food\": [1, 350, 300, 700, 900], \"cafe\": [1, 2, 3, 4, 5],"
                + " \"karaoke\": [1, 2, 3, 4, 5], \"study\": [1, 2, 3, 4, 5] } }");
        assertThrows(IllegalStateException.class, () -> StoreRule.load(file));
    }

    @Test
    void stopsWhenARangeDoesNotStartAtOne(@TempDir Path dir) throws IOException {
        // A range starting at 0 would give score 1 to a station with no store at all.
        Path file = dir.resolve("score-rules.json");
        Files.writeString(file, "{ \"stores\": { \"food\": [0, 350, 550, 700, 900], \"cafe\": [1, 2, 3, 4, 5],"
                + " \"karaoke\": [1, 2, 3, 4, 5], \"study\": [1, 2, 3, 4, 5] } }");
        assertThrows(IllegalStateException.class, () -> StoreRule.load(file));
    }
}
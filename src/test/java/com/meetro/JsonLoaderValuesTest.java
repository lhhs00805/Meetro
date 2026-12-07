package com.meetro;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Wrong values in a facility file must give a clear error with the file name,
 * not a wrong score or a Java stack trace.
 */
class JsonLoaderValuesTest {

    @TempDir
    Path tempDir;

    private Path facilities(String json) throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("facilities"));
        Files.writeString(directory.resolve("gangnam.json"), json);
        return directory;
    }

    private IOException loadError(String json) throws IOException {
        Path directory = facilities(json);
        return assertThrows(IOException.class, () -> JsonLoader.loadFacilities(directory));
    }

    @Test
    void aScoreAboveFiveIsRejected() throws IOException {
        IOException e = loadError("""
                { "station": "Gangnam", "facilities": { "movie": 9 } }
                """);
        assertTrue(e.getMessage().contains("gangnam.json"), e.getMessage());
        assertTrue(e.getMessage().contains("movie"), e.getMessage());
    }

    @Test
    void aNegativeScoreIsRejected() throws IOException {
        IOException e = loadError("""
                { "station": "Gangnam", "facilities": { "cafe": -1 } }
                """);
        assertTrue(e.getMessage().contains("cafe"), e.getMessage());
    }

    @Test
    void aScoreWrittenAsTextGivesTheFileName() throws IOException {
        IOException e = loadError("""
                { "station": "Gangnam", "facilities": { "movie": "five" } }
                """);
        assertTrue(e.getMessage().contains("gangnam.json"), e.getMessage());
        assertTrue(e.getMessage().contains("movie"), e.getMessage());
    }

    @Test
    void facilitiesThatAreNotAnObjectGiveTheFileName() throws IOException {
        IOException e = loadError("""
                { "station": "Gangnam", "facilities": [5, 5, 4] }
                """);
        assertTrue(e.getMessage().contains("gangnam.json"), e.getMessage());
    }

    @Test
    void aCountWrittenAsTextGivesTheFileName() throws IOException {
        IOException e = loadError("""
                { "station": "Gangnam", "facilities": { "cafe": 5 }, "counts": { "cafe": "many" } }
                """);
        assertTrue(e.getMessage().contains("gangnam.json"), e.getMessage());
        assertTrue(e.getMessage().contains("cafe"), e.getMessage());
    }

    @Test
    void scoresFromZeroToFiveAreLoaded() throws IOException {
        Path directory = facilities("""
                { "station": "Gangnam", "facilities": { "study": 0, "food": 5 } }
                """);
        Facility facility = JsonLoader.loadFacilities(directory).get(0);
        assertEquals(0, facility.scoreFor("study"));
        assertEquals(5, facility.scoreFor("food"));
    }
}

package com.meetro;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Reading "places" and "counts" from the facility files, so a result can say why a station got its score.
 */
class JsonLoaderPlacesTest {

    @TempDir
    Path tempDir;

    private Path facilities(String fileName, String json) throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("facilities"));
        Files.writeString(directory.resolve(fileName), json);
        return directory;
    }

    @Test
    void loadsPlacesAndCounts() throws IOException {
        Path directory = facilities("sinchon.json", """
                {
                  "station": "Sinchon",
                  "facilities": { "cafe": 4, "walk": 5 },
                  "counts": { "cafe": 144 },
                  "places": [
                    { "name": "노고산공원", "type": "walk", "size": "big", "points": 3 },
                    { "name": "Example Café", "type": "cafe" }
                  ]
                }
                """);

        Facility facility = JsonLoader.loadFacilities(directory).get(0);

        assertEquals(new Place("노고산공원", "walk", "big", 3), facility.places().get(0));
        assertEquals(new Place("Example Café", "cafe", null, null), facility.places().get(1));
        assertEquals(144, facility.counts().get("cafe"));
        assertEquals("노고산공원 +3", facility.reasonFor("walk").text());
    }

    @Test
    void aFileWithoutPlacesOrCountsHasEmptyOnes() throws IOException {
        Path directory = facilities("hagye.json", """
                { "station": "Hagye", "facilities": { "walk": 3 } }
                """);

        Facility facility = JsonLoader.loadFacilities(directory).get(0);

        assertTrue(facility.places().isEmpty());
        assertTrue(facility.counts().isEmpty());
        assertTrue(facility.reasonFor("walk").isEmpty());
    }

    @Test
    void aPlaceWithoutANameGivesTheFileAndThePosition() throws IOException {
        Path directory = facilities("hagye.json", """
                { "station": "Hagye", "facilities": { "walk": 3 },
                  "places": [ { "name": "A", "type": "walk" }, { "type": "walk" } ] }
                """);

        IOException e = assertThrows(IOException.class, () -> JsonLoader.loadFacilities(directory));
        assertTrue(e.getMessage().contains("places[1]"), e.getMessage());
        assertTrue(e.getMessage().contains("hagye.json"), e.getMessage());
        assertTrue(e.getMessage().contains("name"), e.getMessage());
    }

    @Test
    void placesThatAreNotAListGiveTheFileName() throws IOException {
        Path directory = facilities("hagye.json", """
                { "station": "Hagye", "facilities": { "walk": 3 }, "places": "서울숲" }
                """);

        IOException e = assertThrows(IOException.class, () -> JsonLoader.loadFacilities(directory));
        assertTrue(e.getMessage().contains("hagye.json"), e.getMessage());
    }

    @Test
    void countsThatAreNotAnObjectGiveTheFileName() throws IOException {
        Path directory = facilities("hagye.json", """
                { "station": "Hagye", "facilities": { "cafe": 3 }, "counts": [144] }
                """);

        IOException e = assertThrows(IOException.class, () -> JsonLoader.loadFacilities(directory));
        assertTrue(e.getMessage().contains("hagye.json"), e.getMessage());
    }

    @Test
    void negativePointsAreRejected() throws IOException {
        Path directory = facilities("hagye.json", """
                { "station": "Hagye", "facilities": { "walk": 3 },
                  "places": [ { "name": "A", "type": "walk", "points": -1 } ] }
                """);

        IOException e = assertThrows(IOException.class, () -> JsonLoader.loadFacilities(directory));
        assertTrue(e.getMessage().contains("hagye.json"), e.getMessage());
    }

    @Test
    void negativeCountsGiveTheFileAndThePurpose() throws IOException {
        Path directory = facilities("hagye.json", """
                { "station": "Hagye", "facilities": { "cafe": 3 }, "counts": { "cafe": -3 } }
                """);

        IOException e = assertThrows(IOException.class, () -> JsonLoader.loadFacilities(directory));
        assertTrue(e.getMessage().contains("hagye.json"), e.getMessage());
        assertTrue(e.getMessage().contains("cafe"), e.getMessage());
    }

    @Test
    void aCountOfZeroIsAllowed() throws IOException {
        Path directory = facilities("hagye.json", """
                { "station": "Hagye", "facilities": { "study": 0 }, "counts": { "study": 0 } }
                """);

        Facility facility = JsonLoader.loadFacilities(directory).get(0);
        assertEquals(0, facility.counts().get("study"));
    }

    @Test
    void everyRealFacilityFileCanBeLoaded() throws IOException {
        // the real files must keep loading after FacilityWriter adds places to them
        List<Facility> loaded = JsonLoader.loadFacilities(Path.of("data", "facilities"));
        assertFalse(loaded.isEmpty());
    }
}

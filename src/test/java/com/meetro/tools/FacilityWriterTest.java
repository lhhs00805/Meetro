package com.meetro.tools;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FacilityWriterTest {

    private static final BigParkRule RULE = new BigParkRule(200_000, 2);

    // 어린이대공원 (big), 마들근린공원 (small), 경춘선숲길 (a trail, area 0)
    private static final WalkResult PARKS = new WalkResult(
            List.of("어린이대공원", "마들근린공원", "경춘선숲길"), false,
            Map.of("어린이대공원", 536_000.0, "마들근린공원", 67_157.0, "경춘선숲길", 0.0), List.of());

    @Test
    void veryBigParkCountsAsWeightAndOthersAsOne() {
        assertEquals(2 + 1 + 1, FacilityWriter.walkCount(PARKS, RULE));
    }

    @Test
    void parkJustUnderTheMinimumAreaCountsAsOne() {
        WalkResult result = new WalkResult(List.of("A", "B"), false,
                Map.of("A", 199_999.0, "B", 200_000.0), List.of());
        assertEquals(1 + 2, FacilityWriter.walkCount(result, RULE));
    }

    @Test
    void hanRiverParkCountsOnceAsAVeryBigPark() {
        WalkResult result = new WalkResult(List.of(), true, Map.of(), List.of("뚝섬한강공원", "광나루한강공원"));
        assertEquals(2, FacilityWriter.walkCount(result, RULE));
    }

    @Test
    void walkPlacesSayTheSizeOfEachPark() {
        WalkResult result = new WalkResult(PARKS.bigParks(), true, PARKS.areas(), List.of("뚝섬한강공원"));
        List<JsonObject> places = FacilityWriter.walkPlaces(result, RULE);

        assertEquals(List.of("어린이대공원:big", "마들근린공원:small", "경춘선숲길:trail", "뚝섬한강공원:big"),
                places.stream().map(p -> p.get("name").getAsString() + ":" + p.get("size").getAsString()).toList());
        assertTrue(places.stream().allMatch(p -> p.get("type").getAsString().equals("walk")));
    }

    @Test
    void moviePlacesAreTheCinemaNames() {
        List<JsonObject> places = FacilityWriter.moviePlaces(List.of("CGV 강남", "메가박스 강남"));
        assertEquals("CGV 강남", places.get(0).get("name").getAsString());
        assertEquals("movie", places.get(1).get("type").getAsString());
        assertFalse(places.get(0).has("size"));
    }
}

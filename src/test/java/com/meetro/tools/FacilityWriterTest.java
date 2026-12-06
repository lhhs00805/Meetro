package com.meetro.tools;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FacilityWriterTest {

    private static final WalkRule WALK = new WalkRule(200_000, 3, 3, 2, 1, List.of("불암산"));
    private static final MovieRule MOVIE = new MovieRule(List.of("CGV", "롯데시네마", "메가박스", "CINE Q"), 3, 1);

    @Test
    void walkPlacesSayTheSizeOfEachParkAndLeaveOutMountains() {
        WalkResult result = new WalkResult(
                List.of("어린이대공원", "마들근린공원", "경춘선숲길", "불암산<시공원>"), true,
                Map.of("어린이대공원", 536_000.0, "마들근린공원", 67_157.0, "경춘선숲길", 0.0, "불암산<시공원>", 5_332_422.0),
                List.of("뚝섬한강공원"));
        List<JsonObject> places = FacilityWriter.walkPlaces(result, WALK);

        assertEquals(List.of("어린이대공원:big:3", "마들근린공원:small:1", "경춘선숲길:trail:2", "뚝섬한강공원:big:3"),
                places.stream().map(p -> p.get("name").getAsString() + ":" + p.get("size").getAsString()
                        + ":" + p.get("points").getAsInt()).toList());
        assertTrue(places.stream().allMatch(p -> p.get("type").getAsString().equals("walk")));
    }

    @Test
    void onlyTheFirstPlaceOfAKindGetsPoints() {
        WalkResult result = new WalkResult(List.of("A", "B", "C"), false,
                Map.of("A", 30_000.0, "B", 40_000.0, "C", 500_000.0), List.of());
        List<Integer> points = FacilityWriter.walkPlaces(result, WALK).stream()
                .map(p -> p.get("points").getAsInt()).toList();
        assertEquals(List.of(1, 0, 3), points);
        // so the points add up to the score
        assertEquals(WALK.score(result), points.stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    void moviePlacesSayIfACinemaIsAMultiplex() {
        List<JsonObject> places = FacilityWriter.moviePlaces(List.of("CGV 강남", "강남비디오소극장"), MOVIE);
        assertEquals("CGV 강남", places.get(0).get("name").getAsString());
        assertEquals("big", places.get(0).get("size").getAsString());
        assertEquals(3, places.get(0).get("points").getAsInt());
        assertEquals("small", places.get(1).get("size").getAsString());
        assertEquals(1, places.get(1).get("points").getAsInt());
        assertEquals("movie", places.get(1).get("type").getAsString());
    }
}

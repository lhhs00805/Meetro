package com.meetro.tools;

import com.google.gson.JsonObject;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes the movie and walk scores of every station to data/facilities/ (#20), and the
 * cinemas and parks it found to "places", so people can see why a station got its score.
 * It changes only "movie", "walk", their places, "updated", and its own part of "source",
 * and keeps the other purposes from the store tool or from the hand-collected files.
 *
 * <p>Run it only after the score ranges and the big park rule are chosen in #20 and written
 * in data/sources/score-ranges.json. Without them it stops before writing anything.
 *
 * <p>Run from the project folder:
 * {@code mvn -q compile exec:java "-Dexec.mainClass=com.meetro.tools.FacilityWriter"}
 */
public class FacilityWriter {

    static final List<String> PURPOSES = List.of("movie", "walk");

    public static void main(String[] args) throws Exception {
        Path data = Path.of("data");
        Path sources = data.resolve("sources");
        Path rangesFile = sources.resolve("score-ranges.json");
        Map<String, ScoreRanges> ranges = ScoreRanges.load(rangesFile, PURPOSES);
        BigParkRule bigPark = BigParkRule.load(rangesFile);

        Map<String, GeoPoint> stations = StationLocations.load(data.resolve("lines"));
        MovieCounter movie = new MovieCounter(MovieData.loadCinemas(sources));
        WalkCounter walk = WalkCounter.withParkNames(
                WalkData.loadParks(sources), WalkData.loadHanRiverEntrances(sources));

        Path directory = data.resolve("facilities");
        Map<String, Path> files = FacilityFile.findFiles(directory);
        String ownPart = "movie, walk: open cinemas, big parks, and Han River park entrances within 700m,"
                + " counted from the data in data/sources/ (" + LocalDate.now() + ")";
        String updated = YearMonth.now().toString();

        int newFiles = 0;
        for (Map.Entry<String, GeoPoint> station : stations.entrySet()) {
            List<String> cinemas = movie.count(station.getValue());
            WalkResult parks = walk.count(station.getValue());

            Map<String, Integer> scores = new LinkedHashMap<>();
            scores.put("movie", ranges.get("movie").score(cinemas.size()));
            scores.put("walk", ranges.get("walk").score(walkCount(parks, bigPark)));
            List<JsonObject> places = new ArrayList<>(moviePlaces(cinemas));
            places.addAll(walkPlaces(parks, bigPark));

            if (FacilityFile.write(directory, files, station.getKey(), scores, places, ownPart, updated)) {
                newFiles++;
            }
        }
        System.out.println("Wrote movie and walk scores for " + stations.size() + " stations ("
                + newFiles + " new files) in " + directory);
    }

    /**
     * A very big park counts as {@link BigParkRule#weight()} parks and any other park as 1.
     * A near Han River park counts once, as a very big park.
     */
    static int walkCount(WalkResult result, BigParkRule rule) {
        int count = 0;
        for (String park : result.bigParks()) {
            count += rule.isBig(result.areaOf(park)) ? rule.weight() : 1;
        }
        if (result.hanRiver()) {
            count += rule.weight();
        }
        return count;
    }

    /**
     * The parks as places with a "size": "big" (a very big park or a Han River park),
     * "small", or "trail" (a forest trail). Then a result can show the big parks by name
     * and the others by kind, for example "어린이대공원, 1 small park".
     */
    static List<JsonObject> walkPlaces(WalkResult result, BigParkRule rule) {
        List<JsonObject> places = new ArrayList<>();
        for (String park : result.bigParks()) {
            double area = result.areaOf(park);
            places.add(place(park, "walk", area == 0 ? "trail" : rule.isBig(area) ? "big" : "small"));
        }
        for (String park : result.hanRiverParks()) {
            places.add(place(park, "walk", "big"));
        }
        return places;
    }

    static List<JsonObject> moviePlaces(List<String> cinemas) {
        List<JsonObject> places = new ArrayList<>();
        for (String cinema : cinemas) {
            places.add(place(cinema, "movie", null));
        }
        return places;
    }

    private static JsonObject place(String name, String type, String size) {
        JsonObject place = new JsonObject();
        place.addProperty("name", name);
        place.addProperty("type", type);
        if (size != null) {
            place.addProperty("size", size);
        }
        return place;
    }
}

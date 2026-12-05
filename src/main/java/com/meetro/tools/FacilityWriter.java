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
 * <p>The score rules are in data/sources/score-rules.json (see {@link MovieRule} and
 * {@link WalkRule}). Without that file it stops before writing anything.
 *
 * <p>Run from the project folder:
 * {@code mvn -q compile exec:java "-Dexec.mainClass=com.meetro.tools.FacilityWriter"}
 */
public class FacilityWriter {

    public static void main(String[] args) throws Exception {
        Path data = Path.of("data");
        Path sources = data.resolve("sources");
        ScoreRules rules = ScoreRules.load(sources.resolve("score-rules.json"));

        Map<String, GeoPoint> stations = StationLocations.load(data.resolve("lines"));
        MovieCounter movie = new MovieCounter(MovieData.loadCinemas(sources));
        WalkCounter walk = WalkCounter.withParkNames(
                WalkData.loadParks(sources), WalkData.loadHanRiverEntrances(sources));

        Path directory = data.resolve("facilities");
        Map<String, Path> files = FacilityFile.findFiles(directory);
        String ownPart = "movie, walk: cinemas, parks, forest trails, and Han River park entrances within 700m"
                + " from the data in data/sources/, scored with score-rules.json (" + LocalDate.now() + ")";
        String updated = YearMonth.now().toString();

        int newFiles = 0;
        for (Map.Entry<String, GeoPoint> station : stations.entrySet()) {
            List<String> cinemas = movie.count(station.getValue());
            WalkResult parks = walk.count(station.getValue());

            Map<String, Integer> scores = new LinkedHashMap<>();
            scores.put("movie", rules.movie().score(cinemas));
            scores.put("walk", rules.walk().score(parks));
            List<JsonObject> places = new ArrayList<>(moviePlaces(cinemas, rules.movie()));
            places.addAll(walkPlaces(parks, rules.walk()));

            if (FacilityFile.write(directory, files, station.getKey(), scores, places, ownPart, updated)) {
                newFiles++;
            }
        }
        System.out.println("Wrote movie and walk scores for " + stations.size() + " stations ("
                + newFiles + " new files) in " + directory);
    }

    /**
     * The parks as places with a "size": "big" (a very big park or a Han River park),
     * "small", or "trail" (a forest trail). Mountains that are not counted are left out.
     * Then a result can show why a station got its score, for example "어린이대공원, 1 small park".
     */
    static List<JsonObject> walkPlaces(WalkResult result, WalkRule rule) {
        List<JsonObject> places = new ArrayList<>();
        for (String park : result.bigParks()) {
            if (!rule.isExcluded(park)) {
                places.add(place(park, "walk", rule.sizeOf(result.areaOf(park))));
            }
        }
        for (String park : result.hanRiverParks()) {
            places.add(place(park, "walk", "big"));
        }
        return places;
    }

    /** The cinemas as places with a "size": "big" for a multiplex and "small" for other cinemas. */
    static List<JsonObject> moviePlaces(List<String> cinemas, MovieRule rule) {
        List<JsonObject> places = new ArrayList<>();
        for (String cinema : cinemas) {
            places.add(place(cinema, "movie", rule.isMultiplex(cinema) ? "big" : "small"));
        }
        return places;
    }

    private static JsonObject place(String name, String type, String size) {
        JsonObject place = new JsonObject();
        place.addProperty("name", name);
        place.addProperty("type", type);
        place.addProperty("size", size);
        return place;
    }
}

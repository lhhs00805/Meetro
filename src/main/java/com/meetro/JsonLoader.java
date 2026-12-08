package com.meetro;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Loads subway lines and facility scores (with the places behind them) from JSON files.
 */
public class JsonLoader {
    /** Facility scores go from 0 (none) to 5 (a lot). */
    private static final int MAX_SCORE = 5;

    private static JsonElement requireField(
            JsonObject json, String field, Path file)
            throws IOException {
        if (!json.has(field) || json.get(field).isJsonNull()) {
            throw new IOException("Missing field '" + field
                    + "' in " + file.getFileName());
        }
        return json.get(field);
    }

    public static List<Line> loadLines(Path directory) throws IOException {
        List<Line> lines = new ArrayList<>();

        for (Path file : jsonFiles(directory)) {
            JsonObject json = readJson(file);

            String name = requireField(json, "line", file).getAsString();
            boolean circular = requireField(json, "circular", file).getAsBoolean();

            List<String> stations = new ArrayList<>();
            JsonArray stationArray = requireField(json, "stations", file).getAsJsonArray();

            for (JsonElement element : stationArray) {
                JsonObject station = element.getAsJsonObject();
                stations.add(requireField(station, "name", file).getAsString());
            }

            lines.add(new Line(name, circular, stations));
        }

        return lines;
    }

    /**
     * Loads Korean names keyed by canonical English station names.
     */
    public static Map<String, String> loadKoreanNames(Path directory)
            throws IOException {
        Map<String, String> koreanNames = new TreeMap<>();

        for (Path file : jsonFiles(directory)) {
            JsonObject json = readJson(file);
            JsonArray stationArray = requireField(
                    json, "stations", file).getAsJsonArray();

            for (JsonElement element : stationArray) {
                JsonObject station = element.getAsJsonObject();

                String name = requireField(
                        station, "name", file).getAsString();

                if (station.has("ko")
                        && !station.get("ko").isJsonNull()) {
                    String korean = station.get("ko").getAsString().trim();

                    if (!korean.isEmpty()) {
                        koreanNames.put(name, korean);
                    }
                }
            }
        }

        return koreanNames;
    }

    public static List<Facility> loadFacilities(Path directory)
            throws IOException {
        List<Facility> facilities = new ArrayList<>();

        for (Path file : jsonFiles(directory)) {
            JsonObject json = readJson(file);

            String station = requireField(json, "station", file).getAsString();
            JsonElement scoresElement = requireField(json, "facilities", file);
            if (!scoresElement.isJsonObject()) {
                throw new IOException("'facilities' must be an object like { \"cafe\": 4 } in " + file.getFileName());
            }
            Map<String, Integer> scores = new TreeMap<>();

            for (Map.Entry<String, JsonElement> entry
                    : scoresElement.getAsJsonObject().entrySet()) {
                String what = "facilities." + entry.getKey() + " in " + file.getFileName();
                int score = wholeNumber(entry.getValue(), what);
                if (score < 0 || score > MAX_SCORE) {
                    throw new IOException(what + " must be from 0 to " + MAX_SCORE + ", but it is " + score);
                }
                scores.put(entry.getKey(), score);
            }

            facilities.add(new Facility(station, scores, readPlaces(json, file), readCounts(json, file)));
        }

        return facilities;
    }

    /**
     * Reads "places": a list of { "name", "type", "size", "points" }. "size" and "points" are
     * optional. A missing or empty "places" gives an empty list.
     */
    private static List<Place> readPlaces(JsonObject json, Path file) throws IOException {
        List<Place> places = new ArrayList<>();
        if (!json.has("places") || json.get("places").isJsonNull()) {
            return places;
        }
        if (!json.get("places").isJsonArray()) {
            throw new IOException("'places' must be a list in " + file.getFileName());
        }
        JsonArray array = json.getAsJsonArray("places");
        for (int i = 0; i < array.size(); i++) {
            String where = "places[" + i + "] in " + file.getFileName();
            if (!array.get(i).isJsonObject()) {
                throw new IOException(where + " must be an object like { \"name\": ..., \"type\": ... }");
            }
            JsonObject place = array.get(i).getAsJsonObject();
            String name = requireText(place, "name", where);
            String type = requireText(place, "type", where);
            String size = place.has("size") && !place.get("size").isJsonNull()
                    ? place.get("size").getAsString() : null;
            Integer points = null;
            if (place.has("points") && !place.get("points").isJsonNull()) {
                points = wholeNumber(place.get("points"), "points of " + where);
                if (points < 0) {
                    throw new IOException(where + " has negative points: " + points);
                }
            }
            places.add(new Place(name, type, size, points));
        }
        return places;
    }

    /** Reads "counts": purpose → number of places. A missing "counts" gives an empty map. */
    private static Map<String, Integer> readCounts(JsonObject json, Path file) throws IOException {
        Map<String, Integer> counts = new TreeMap<>();
        if (!json.has("counts") || json.get("counts").isJsonNull()) {
            return counts;
        }
        if (!json.get("counts").isJsonObject()) {
            throw new IOException("'counts' must be an object like { \"cafe\": 144 } in " + file.getFileName());
        }
        for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("counts").entrySet()) {
            int count = wholeNumber(entry.getValue(), "counts." + entry.getKey() + " in " + file.getFileName());
            if (count < 0) {
                throw new IOException("counts." + entry.getKey() + " in " + file.getFileName()
                        + " is negative: " + count);
            }
            counts.put(entry.getKey(), count);
        }
        return counts;
    }

    /**
     * Reads a whole number like 3. Text like "five" or a number like 2.5 gives an error
     * that says which value is wrong, instead of a Java exception.
     */
    private static int wholeNumber(JsonElement value, String what) throws IOException {
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
            double number = value.getAsDouble();
            if (number == Math.rint(number) && Math.abs(number) <= Integer.MAX_VALUE) {
                return (int) number;
            }
        }
        throw new IOException(what + " must be a whole number, but it is " + value);
    }

    private static String requireText(JsonObject json, String field, String where) throws IOException {
        if (!json.has(field) || json.get(field).isJsonNull() || json.get(field).getAsString().isBlank()) {
            throw new IOException(where + " has no '" + field + "'");
        }
        return json.get(field).getAsString();
    }

    private static JsonObject readJson(Path file) throws IOException {
        JsonElement json;
        try (Reader reader = Files.newBufferedReader(file)) {
            json = JsonParser.parseReader(reader);
        } catch (JsonParseException e) {
            throw new IOException("Invalid JSON in " + file.getFileName()
                    + ": " + e.getMessage(), e);
        }
        if (json.isJsonNull()) {
            throw new IOException("Invalid JSON in " + file.getFileName() + ": the file is empty");
        }
        if (!json.isJsonObject()) {
            throw new IOException("Invalid JSON in " + file.getFileName()
                    + ": the file must start with { and end with }");
        }
        return json.getAsJsonObject();
    }

    private static List<Path> jsonFiles(Path directory) throws IOException {
        try (Stream<Path> files = Files.list(directory)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName()
                            .toString().endsWith(".json"))
                    .sorted()
                    .toList();
        }
    }
}

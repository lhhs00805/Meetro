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
 * Loads subway lines and facility scores from JSON files.
 */
public class JsonLoader {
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
            JsonObject scoresJson = requireField(json, "facilities", file).getAsJsonObject();
            Map<String, Integer> scores = new TreeMap<>();

            for (Map.Entry<String, JsonElement> entry
                    : scoresJson.entrySet()) {
                scores.put(entry.getKey(), entry.getValue().getAsInt());
            }

            facilities.add(new Facility(station, scores));
        }

        return facilities;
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

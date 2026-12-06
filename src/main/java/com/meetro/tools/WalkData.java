package com.meetro.tools;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the park and Han River entrance files in data/sources/.
 */
public final class WalkData {

    private WalkData() {
    }

    /** Big parks (circles) from parks.json and long parks (paths) from linear-parks.json. */
    public static List<Park> loadParks(Path sources) throws IOException {
        List<Park> parks = new ArrayList<>();
        for (JsonElement e : read(sources.resolve("parks.json")).getAsJsonArray("parks")) {
            JsonObject p = e.getAsJsonObject();
            parks.add(Park.circle(p.get("name").getAsString(), point(p), p.get("area").getAsDouble()));
        }
        for (JsonElement e : read(sources.resolve("linear-parks.json")).getAsJsonArray("parks")) {
            JsonObject p = e.getAsJsonObject();
            List<GeoPoint> path = new ArrayList<>();
            for (JsonElement pair : p.getAsJsonArray("path")) {
                // each point is [lat, lng]
                path.add(new GeoPoint(pair.getAsJsonArray().get(0).getAsDouble(),
                        pair.getAsJsonArray().get(1).getAsDouble()));
            }
            parks.add(Park.path(p.get("name").getAsString(), path));
        }
        return parks;
    }

    /** Han River park entrances (나들목) from hangang-entrances.json. */
    public static List<GeoPoint> loadEntrances(Path sources) throws IOException {
        List<GeoPoint> entrances = new ArrayList<>();
        for (JsonElement e : read(sources.resolve("hangang-entrances.json")).getAsJsonArray("entrances")) {
            entrances.add(point(e.getAsJsonObject()));
        }
        return entrances;
    }

    /** Han River park entrances with the name of the park each one leads to. */
    public static List<Entrance> loadHanRiverEntrances(Path sources) throws IOException {
        List<Entrance> entrances = new ArrayList<>();
        for (JsonElement e : read(sources.resolve("hangang-entrances.json")).getAsJsonArray("entrances")) {
            JsonObject entrance = e.getAsJsonObject();
            entrances.add(new Entrance(entrance.get("park").getAsString(), point(entrance)));
        }
        return entrances;
    }

    static GeoPoint point(JsonObject json) {
        return new GeoPoint(json.get("lat").getAsDouble(), json.get("lng").getAsDouble());
    }

    static JsonObject read(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
    }
}

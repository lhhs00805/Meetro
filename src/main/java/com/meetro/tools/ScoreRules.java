package com.meetro.tools;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * The movie and walk score rules from data/sources/score-rules.json (#20).
 * The numbers are in a file, not in the code, so the team can change them without a code change.
 */
public record ScoreRules(MovieRule movie, WalkRule walk) {

    /**
     * @throws IllegalStateException if the file or a rule is missing, so nothing is written
     *         before the rules are chosen
     */
    public static ScoreRules load(Path file) throws IOException {
        if (!Files.exists(file)) {
            throw new IllegalStateException(file + " does not exist. Choose the score rules in #20 first.");
        }
        JsonObject json = WalkData.read(file);
        JsonObject movie = section(json, "movie", file);
        JsonObject walk = section(json, "walk", file);
        return new ScoreRules(
                new MovieRule(strings(movie, "multiplexBrands"),
                        movie.get("multiplexPoints").getAsInt(), movie.get("otherPoints").getAsInt()),
                new WalkRule(walk.get("bigParkMinArea").getAsDouble(), walk.get("bigParkPoints").getAsInt(),
                        walk.get("hanRiverPoints").getAsInt(), walk.get("trailPoints").getAsInt(),
                        walk.get("smallParkPoints").getAsInt(), strings(walk, "excludedParks")));
    }

    private static JsonObject section(JsonObject json, String name, Path file) {
        if (!json.has(name) || !json.get(name).isJsonObject()) {
            throw new IllegalStateException("No \"" + name + "\" rule in " + file + ". Choose it in #20 first.");
        }
        return json.getAsJsonObject(name);
    }

    private static List<String> strings(JsonObject json, String field) {
        List<String> list = new ArrayList<>();
        for (JsonElement e : json.getAsJsonArray(field)) {
            list.add(e.getAsString());
        }
        return list;
    }
}

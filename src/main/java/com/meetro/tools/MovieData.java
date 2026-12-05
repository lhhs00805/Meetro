package com.meetro.tools;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads data/sources/cinemas.json.
 */
public final class MovieData {

    private MovieData() {
    }

    public static List<Cinema> loadCinemas(Path sources) throws IOException {
        List<Cinema> cinemas = new ArrayList<>();
        for (JsonElement e : WalkData.read(sources.resolve("cinemas.json")).getAsJsonArray("cinemas")) {
            JsonObject c = e.getAsJsonObject();
            cinemas.add(new Cinema(c.get("name").getAsString(),
                    c.get("screens").getAsInt(), WalkData.point(c)));
        }
        return cinemas;
    }
}

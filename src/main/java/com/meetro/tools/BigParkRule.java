package com.meetro.tools;

import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * How a very big park counts for walk: a park of {@code minArea} ㎡ or more counts as
 * {@code weight} parks. A Han River park also counts as a very big park.
 *
 * <p>For example, with minArea 200,000 and weight 2, 어린이대공원 (about 536,000㎡) and
 * a small park near the same station count as 2 + 1 = 3. We choose the numbers together
 * in #20 and keep them in data/sources/score-ranges.json under "walkBigPark".
 */
public record BigParkRule(double minArea, int weight) {

    public BigParkRule {
        if (minArea <= 0) {
            throw new IllegalArgumentException("minArea must be more than 0, got " + minArea);
        }
        if (weight < 1) {
            throw new IllegalArgumentException("weight must be 1 or more, got " + weight);
        }
    }

    /** True if a park of this area counts as a very big park. A trail (area 0) never does. */
    public boolean isBig(double area) {
        return area >= minArea;
    }

    /**
     * Reads {@code "walkBigPark": { "minArea": 200000, "weight": 2 }} from the file.
     *
     * @throws IllegalStateException if it is missing, so we never write before it is chosen
     */
    public static BigParkRule load(Path file) throws IOException {
        if (!Files.exists(file)) {
            throw new IllegalStateException(file + " does not exist. Choose the score ranges in #20 first.");
        }
        JsonObject json = WalkData.read(file);
        if (!json.has("walkBigPark") || !json.get("walkBigPark").isJsonObject()) {
            throw new IllegalStateException("No \"walkBigPark\" rule in " + file + ". Choose it in #20 first.");
        }
        JsonObject rule = json.getAsJsonObject("walkBigPark");
        return new BigParkRule(rule.get("minArea").getAsDouble(), rule.get("weight").getAsInt());
    }
}

package com.meetro.tools;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The score ranges for food, cafe, karaoke, and study (#20), from the "stores" part of
 * data/sources/score-rules.json. The numbers are in a file, so the team can change them
 * without a code change.
 *
 * <p>The scores compare our stations with each other. A study score of 0 means that no study
 * café was found with our data and rules (the public data and the "스터디카페" name rule),
 * not that there is surely none.
 *
 * @param minimums purpose → the smallest count for scores 1, 2, 3, 4, and 5
 */
public record StoreRule(Map<String, List<Integer>> minimums) {

    public static final List<String> PURPOSES = List.of("food", "cafe", "karaoke", "study");

    public StoreRule {
        for (String purpose : PURPOSES) {
            List<Integer> list = minimums.get(purpose);
            if (list == null || list.size() != 5) {
                throw new IllegalStateException("\"" + purpose + "\" needs 5 numbers, got " + list);
            }
            if (list.get(0) != 1) {
                // 0 places must always be score 0, so score 1 starts at 1 place
                throw new IllegalStateException("\"" + purpose + "\" must start at 1, got " + list);
            }
            for (int i = 1; i < list.size(); i++) {
                if (list.get(i) <= list.get(i - 1)) {
                    throw new IllegalStateException("\"" + purpose + "\" must go up, got " + list);
                }
            }
        }
        minimums = Map.copyOf(minimums);
    }

    /**
     * @throws IllegalStateException if the file or a range is missing, so nothing is written
     *         before the ranges are chosen
     */
    public static StoreRule load(Path file) throws IOException {
        if (!Files.exists(file)) {
            throw new IllegalStateException(file + " does not exist. Choose the score ranges in #20 first.");
        }
        JsonObject json = WalkData.read(file);
        if (!json.has("stores") || !json.get("stores").isJsonObject()) {
            throw new IllegalStateException("No \"stores\" ranges in " + file + ". Choose them in #20 first.");
        }
        JsonObject stores = json.getAsJsonObject("stores");
        Map<String, List<Integer>> minimums = new LinkedHashMap<>();
        for (String purpose : PURPOSES) {
            if (!stores.has(purpose) || !stores.get(purpose).isJsonArray()) {
                throw new IllegalStateException("No \"" + purpose + "\" range in " + file + ".");
            }
            List<Integer> list = new ArrayList<>();
            JsonArray array = stores.getAsJsonArray(purpose);
            for (JsonElement e : array) {
                list.add(e.getAsInt());
            }
            minimums.put(purpose, list);
        }
        return new StoreRule(minimums);
    }

    /** The 0–5 score for a count, e.g. food 352 → 2. */
    public int score(String purpose, int count) {
        List<Integer> list = minimums.get(purpose);
        if (list == null) {
            throw new IllegalArgumentException("Unknown purpose: " + purpose);
        }
        int score = 0;
        for (int i = 0; i < list.size(); i++) {
            if (count >= list.get(i)) {
                score = i + 1;
            }
        }
        return score;
    }
}
package com.meetro.tools;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Updates the scores and places of some purposes in data/facilities/&lt;station&gt;.json and keeps the rest.
 *
 * <p>Two tools write these files (#20): the store tool writes food, cafe, karaoke, and study,
 * and FacilityWriter writes movie and walk. Each tool changes only its own purposes, its own
 * places (by "type"), its own "counts", and its own part of "source". The parts of "source" are joined with " | ", and each part starts with its
 * purposes, for example:
 * {@code "food, cafe, karaoke, study: ... | movie, walk: ..."}.
 */
public final class FacilityFile {

    /** The order of the purposes in a file. */
    public static final List<String> PURPOSES = List.of("food", "cafe", "movie", "karaoke", "study", "walk");

    static final String SEPARATOR = " | ";

    /** Keeps characters like the ' in "Children's Grand Park" as they are. Plain Gson would escape them. */
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private FacilityFile() {
    }

    /**
     * The file name for a station, with the four steps in CONTRIBUTING (#6, #9):
     * "Hongik Univ." → "hongik-univ.json", "Euljiro 3(sam)-ga" → "euljiro-3-ga.json".
     */
    public static String fileName(String station) {
        String name = station.replaceAll("\\(.*?\\)", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        return name + ".json";
    }

    /** Station name → its file, read from the "station" field of every file in the folder. */
    public static Map<String, Path> findFiles(Path directory) throws IOException {
        Map<String, Path> files = new HashMap<>();
        if (!Files.isDirectory(directory)) {
            return files;
        }
        try (Stream<Path> list = Files.list(directory)) {
            for (Path file : list.filter(f -> f.toString().endsWith(".json")).sorted().toList()) {
                files.put(WalkData.read(file).get("station").getAsString(), file);
            }
        }
        return files;
    }

    /**
     * Writes the scores to the station's file: the existing file if there is one,
     * otherwise a new file named with {@link #fileName}.
     *
     * @param files    station name → existing file, from {@link #findFiles}
     * @param places   the places this tool found, each with a "type" that is one of its purposes
     * @param ownPart  this tool's part of "source", starting with its purposes ("movie, walk: ...")
     * @return true if a new file was made
     */
    public static boolean write(Path directory, Map<String, Path> files, String station,
                                Map<String, Integer> scores, List<JsonObject> places,
                                String ownPart, String updated) throws IOException {
        return write(directory, files, station, scores, places, Map.of(), ownPart, updated);
    }

    /**
     * Same as above, and also writes "counts": the number of places for purposes with too many
     * places to list, like { "cafe": 144 }. Then a result can show "144 cafés within 700m".
     * Counts of other purposes are kept.
     */
    public static boolean write(Path directory, Map<String, Path> files, String station,
                                Map<String, Integer> scores, List<JsonObject> places, Map<String, Integer> counts,
                                String ownPart, String updated) throws IOException {
        Path file = files.getOrDefault(station, directory.resolve(fileName(station)));
        boolean isNew = !Files.exists(file);
        JsonObject old = isNew ? null : WalkData.read(file);
        Files.createDirectories(directory);
        Files.writeString(file, format(update(old, station, scores, places, counts, ownPart, updated)),
                StandardCharsets.UTF_8);
        return isNew;
    }

    /**
     * A copy of the file with new scores and places for some purposes. Scores and places
     * of other purposes, and any other fields, are kept. With no old file, the new file has
     * only the given purposes.
     */
    static JsonObject update(JsonObject old, String station, Map<String, Integer> scores,
                             List<JsonObject> places, String ownPart, String updated) {
        return update(old, station, scores, places, Map.of(), ownPart, updated);
    }

    static JsonObject update(JsonObject old, String station, Map<String, Integer> scores,
                             List<JsonObject> places, Map<String, Integer> counts,
                             String ownPart, String updated) {
        if (old != null && !old.get("station").getAsString().equals(station)) {
            throw new IllegalArgumentException("The file is for " + old.get("station").getAsString()
                    + ", not " + station);
        }
        JsonObject facilities = old == null ? new JsonObject() : old.getAsJsonObject("facilities").deepCopy();
        scores.forEach(facilities::addProperty);

        JsonObject result = new JsonObject();
        result.addProperty("station", station);
        result.addProperty("updated", updated);
        String oldSource = old != null && old.has("source") ? old.get("source").getAsString() : null;
        result.addProperty("source", mergeSource(oldSource, ownPart, scores.keySet().stream().toList()));
        result.add("facilities", facilities);
        // counts: keep the other purposes, replace this tool's purposes, and leave the field out if empty
        JsonObject newCounts = old != null && old.has("counts") ? old.getAsJsonObject("counts").deepCopy() : new JsonObject();
        for (String purpose : scores.keySet()) {
            newCounts.remove(purpose);
        }
        counts.forEach(newCounts::addProperty);
        if (!newCounts.isEmpty()) {
            result.add("counts", newCounts);
        }
        JsonArray oldPlaces = old != null && old.has("places") ? old.getAsJsonArray("places") : new JsonArray();
        result.add("places", mergePlaces(oldPlaces, places, scores.keySet()));
        if (old != null) {
            for (Map.Entry<String, JsonElement> e : old.entrySet()) {
                // "counts" was already merged above (and left out if it became empty)
                if (!result.has(e.getKey()) && !e.getKey().equals("counts")) {
                    result.add(e.getKey(), e.getValue().deepCopy());
                }
            }
        }
        return result;
    }

    /**
     * Keeps the old places whose "type" is not one of this tool's purposes, adds this tool's
     * places, and sorts them by the order of {@link #PURPOSES} (the order inside one type stays).
     */
    static JsonArray mergePlaces(JsonArray oldPlaces, List<JsonObject> ownPlaces, Set<String> ownPurposes) {
        List<JsonObject> merged = new ArrayList<>();
        for (JsonElement e : oldPlaces) {
            JsonObject place = e.getAsJsonObject();
            if (!ownPurposes.contains(typeOf(place))) {
                merged.add(place.deepCopy());
            }
        }
        merged.addAll(ownPlaces);
        merged.sort(Comparator.comparingInt(p -> {
            int index = PURPOSES.indexOf(typeOf(p));
            return index < 0 ? PURPOSES.size() : index;
        }));
        JsonArray array = new JsonArray();
        merged.forEach(array::add);
        return array;
    }

    private static String typeOf(JsonObject place) {
        return place.has("type") ? place.get("type").getAsString() : "";
    }

    /**
     * Replaces this tool's part of "source" and keeps the other parts, in the order of
     * {@link #PURPOSES}. An old source without purposes at the start (the hand-collected files)
     * now describes only the other purposes, so they are written in front of it.
     */
    static String mergeSource(String oldSource, String ownPart, List<String> ownPurposes) {
        List<String> parts = new ArrayList<>();
        if (oldSource != null && !oldSource.isBlank()) {
            for (String part : oldSource.split(" \\| ")) {
                String first = firstPurpose(part);
                if (first == null) {
                    List<String> others = PURPOSES.stream().filter(p -> !ownPurposes.contains(p)).toList();
                    parts.add(String.join(", ", others) + ": " + part.trim());
                } else if (!ownPurposes.contains(first)) {
                    parts.add(part.trim());
                }
            }
        }
        parts.add(ownPart);
        parts.sort(Comparator.comparingInt(p -> {
            String first = firstPurpose(p);
            return first == null ? PURPOSES.size() : PURPOSES.indexOf(first);
        }));
        return String.join(SEPARATOR, parts);
    }

    /** "movie, walk: ..." → "movie". Null if the part does not start with a purpose. */
    static String firstPurpose(String part) {
        String text = part.trim();
        for (String purpose : PURPOSES) {
            if (text.startsWith(purpose + ",") || text.startsWith(purpose + ":")) {
                return purpose;
            }
        }
        return null;
    }

    /**
     * The file text in the same layout as the hand-made files, so a Git diff shows
     * only the values that changed: one field per line, and all scores on one line.
     */
    static String format(JsonObject file) {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, JsonElement> e : file.entrySet()) {
            String value;
            if (e.getKey().equals("facilities") || e.getKey().equals("counts")) {
                value = formatScores(e.getValue().getAsJsonObject());
            } else if (e.getKey().equals("places")) {
                value = formatPlaces(e.getValue().getAsJsonArray());
            } else {
                value = GSON.toJson(e.getValue());
            }
            lines.add("  " + GSON.toJson(e.getKey()) + ": " + value);
        }
        return "{\n" + String.join(",\n", lines) + "\n}";
    }

    /** "[]" when empty, otherwise one place per line, like the README example. */
    private static String formatPlaces(JsonArray places) {
        if (places.isEmpty()) {
            return "[]";
        }
        List<String> items = new ArrayList<>();
        for (JsonElement e : places) {
            List<String> fields = new ArrayList<>();
            for (Map.Entry<String, JsonElement> field : e.getAsJsonObject().entrySet()) {
                fields.add(GSON.toJson(field.getKey()) + ": " + GSON.toJson(field.getValue()));
            }
            items.add("    { " + String.join(", ", fields) + " }");
        }
        return "[\n" + String.join(",\n", items) + "\n  ]";
    }

    private static String formatScores(JsonObject scores) {
        List<String> keys = new ArrayList<>(scores.keySet());
        keys.sort(Comparator.comparingInt(k -> PURPOSES.contains(k) ? PURPOSES.indexOf(k) : PURPOSES.size()));
        List<String> items = new ArrayList<>();
        for (String key : keys) {
            items.add(GSON.toJson(key) + ": " + scores.get(key).getAsInt());
        }
        return "{ " + String.join(", ", items) + " }";
    }
}

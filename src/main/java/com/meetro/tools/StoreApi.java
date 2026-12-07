package com.meetro.tools;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Gets the stores near a point from the public data API (소상공인 상가정보, #20).
 *
 * <p>The key comes from the DATA_GO_KR_KEY environment variable, never from the code.
 */
public class StoreApi {

    static final String BASE_URL =
            "https://apis.data.go.kr/B553077/api/open/sdsc2/storeListInRadius";

    /** About a 10-minute walk, the same distance as the other purposes. */
    static final int RADIUS_M = 700;

    /** The most stores the API sends on one page. */
    static final int ROWS_PER_PAGE = 1000;

    /** One page of the answer: the stores on this page and the total for the area. */
    record Page(List<Store> stores, int totalCount) {
    }

    private final String key;
    private final HttpClient http = HttpClient.newHttpClient();

    public StoreApi(String key) {
        this.key = key;
    }

    /** Makes a StoreApi with the key from DATA_GO_KR_KEY, or stops with a clear message. */
    public static StoreApi fromEnvironment() {
        String key = System.getenv("DATA_GO_KR_KEY");
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("Set the DATA_GO_KR_KEY environment variable first.");
        }
        return new StoreApi(key.trim());
    }
    /** The address for one page. The key is in it, so we never print it. */
    private String url(double lat, double lng, int page) {
        String safeKey = key.contains("%") ? key : URLEncoder.encode(key, StandardCharsets.UTF_8);
        return BASE_URL
                + "?serviceKey=" + safeKey
                + "&pageNo=" + page
                + "&numOfRows=" + ROWS_PER_PAGE
                + "&radius=" + RADIUS_M
                + "&cx=" + lng
                + "&cy=" + lat
                + "&type=json";
    }

    /** Sends the request and returns the answer text. */
    private String get(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<String> response =
                http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new IOException("The API answered with HTTP " + response.statusCode());
        }
        return response.body();
    }

        /** Reads one page of the answer. An error never becomes "0 stores". */
    static Page parse(String answer) throws IOException {
        try {
            JsonObject json = JsonParser.parseString(answer).getAsJsonObject();

            String code = json.getAsJsonObject("header").get("resultCode").getAsString();
            if (code.equals("03")) {
                return new Page(List.of(), 0);
            }
            if (!code.equals("00")) {
                throw new IOException("The API sent an error: " + shorten(answer));
            }

            JsonObject body = json.getAsJsonObject("body");
            List<Store> stores = new ArrayList<>();
            for (JsonElement element : body.getAsJsonArray("items")) {
                JsonObject item = element.getAsJsonObject();
                stores.add(new Store(
                        item.get("bizesNm").getAsString(),
                        item.get("indsLclsCd").getAsString(),
                        item.get("indsMclsCd").getAsString(),
                        item.get("indsSclsCd").getAsString()));
            }
            return new Page(stores, body.get("totalCount").getAsInt());
        } catch (RuntimeException e) {
            throw new IOException("Unexpected answer from the API: " + shorten(answer));
        }
    }

    /** The first 200 characters, so an error message stays short. */
    private static String shorten(String text) {
        return text.length() <= 200 ? text : text.substring(0, 200) + "...";
    }

    /** All stores within {@link #RADIUS_M} of the point, from every page. */
    public List<Store> storesNear(double lat, double lng) throws IOException, InterruptedException {
        return collect(page -> parse(get(url(lat, lng, page))));
    }

    /** Reads one page of the answer. Tests give fake pages, so they need no internet. */
    interface PageSource {
        Page read(int page) throws IOException, InterruptedException;
    }

    /**
     * Reads page 1, 2, 3, ... until it has the total count from page 1.
     * A real 0 (no stores at all) is fine on page 1. Later, an empty page or a different
     * total count means the answer is broken, so it stops with an error instead of
     * returning only part of the stores.
     */
    static List<Store> collect(PageSource source) throws IOException, InterruptedException {
        Page first = source.read(1);
        int expected = first.totalCount();
        List<Store> all = new ArrayList<>(first.stores());
        int page = 1;
        while (all.size() < expected) {
            page++;
            Page next = source.read(page);
            if (next.totalCount() != expected) {
                throw new IOException("Page " + page + " says " + next.totalCount()
                        + " stores, but page 1 said " + expected);
            }
            if (next.stores().isEmpty()) {
                throw new IOException("Got only " + all.size() + " of " + expected
                        + " stores: page " + page + " was empty");
            }
            all.addAll(next.stores());
        }
        return all;
    }

    /**
     * Tries one point and prints the counts. Example (홍대입구):
     * {@code mvn -q compile exec:java "-Dexec.mainClass=com.meetro.tools.StoreApi" "-Dexec.args=37.55679 126.923708"}
     */
    public static void main(String[] args) throws Exception {
        double lat = Double.parseDouble(args[0]);
        double lng = Double.parseDouble(args[1]);
        List<Store> stores = fromEnvironment().storesNear(lat, lng);
        System.out.println("All stores: " + stores.size());
        for (String purpose : List.of("food", "cafe", "karaoke", "study")) {
            System.out.println(purpose + ": " + StoreCounter.count(stores, purpose));
        }
    }
}
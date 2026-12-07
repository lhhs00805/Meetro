package com.meetro;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

/**
 * Tests the console with fake input and small fake data.
 * Name matching, input rules, and results have their own tests;
 * here we check that the console asks, asks again, and prints correctly.
 */
class ConsoleAppTest {

    // Map: A - B - C - D - E. Facilities: B (cafe 5, movie 0), C (cafe 3, movie 4), D (cafe 1).
    private final MeetroService service = new MeetroService(
            new SubwayGraph(List.of(new Line("Test", false, List.of("A", "B", "C", "D", "E")))),
            List.of(new Facility("B", Map.of("cafe", 5, "movie", 0)),
                    new Facility("C", Map.of("cafe", 3, "movie", 4)),
                    new Facility("D", Map.of("cafe", 1))),
            Map.of("A", "강남", "E", "성수"));

    private String run(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        new ConsoleApp(new Scanner(input), out, service).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void printsTheRecommendedStations() {
        // 2 people (A, E), cafe, Enter for the default travel mode, then quit
        String output = run("2\nA\nE\ncafe\n\nN\n");

        assertTrue(output.contains("1. C  (score"), output);
        assertTrue(output.contains("Person 1 (A): 2 stops, about 4 min"), output);
        assertTrue(output.contains("Cafe score: 3 / 5"), output);
        assertTrue(output.contains("* Only stations with facility data (3 of 5)"), output);
    }

    @Test
    void showsOnlyTheStationsThatFit() {
        String output = run("2\nA\nE\nmovie\n1\nN\n");
        String results = output.substring(output.indexOf("Recommended stations"));   // skip the menus

        assertTrue(results.contains("1. C"), results);
        assertFalse(results.contains("2. "), results);
    }

    @Test
    void showsAMessageWhenNoStationFits() {
        String output = run("2\nA\nE\nkaraoke\n1\nN\n");

        assertTrue(output.contains("No station has a place"), output);
    }

    @Test
    void asksAgainAfterBadAnswers() {
        // "1" person, unknown station "Z", "abc" purpose, "3" travel mode, "x" for search again
        String output = run("1\n2\nZ\na\nE\nabc\n2\n3\n1\nx\nN\n");

        assertTrue(output.contains("Please enter a number from 2 to 6."), output);
        assertTrue(output.contains("Unknown station: \"Z\""), output);
        assertTrue(output.contains("or a purpose name."), output);
        assertTrue(output.contains("Please enter 1 or 2."), output);
        assertTrue(output.contains("Please enter Y or N."), output);
        assertTrue(output.contains("1. C"), output);
    }

    @Test
    void sameStartStationGivesZeroStopsAndSearchAgainWorks() {
        String output = run("2\nA\nE\n2\n1\nY\n2\nB\nB\n2\n1\nN\n");

        assertTrue(output.contains("Person 1 (B): 0 stops"), output);
        assertTrue(output.contains("Bye!"), output);
    }

    @Test
    void asksForANameWhenTheStationIsEmpty() {
        String output = run("2\n\nA\nE\n2\n1\nN\n");

        assertTrue(output.contains("Please enter a station name."), output);
        assertTrue(output.contains("Person 1 (A)"), output);
    }

    @Test
    void showsTheFairTravelModeText() {
        String output = run("2\nA\nE\n2\n1\nN\n");

        assertTrue(output.contains("1. Fair (default): make the longest trip as short as possible"), output);
    }

    @Test
    void acceptsKoreanStationNames() {
        String output = run("2\n강남역\n성수\n2\n1\nN\n");

        assertTrue(output.contains("1. C  (score"), output);
        assertTrue(output.contains("Person 1 (A)"), output);
        assertTrue(output.contains("Person 2 (E)"), output);
        assertFalse(output.contains("Unknown station"), output);
    }

    @Test
    void asksAgainAfterUnknownKoreanStation() {
        String output = run("2\n없는역\n강남\n성수\n2\n1\nN\n");

        assertTrue(output.contains("Unknown station: \"없는역\"."), output);
        assertTrue(output.contains("Type 'list' to see all stations."), output);
        assertTrue(output.contains("Person 1 (A)"), output);
    }

    @Test
    void stopsCleanlyWhenTheInputEnds() {
        String output = run("2\nA\n");

        assertTrue(output.contains("Input ended. Bye!"), output);
    }
}

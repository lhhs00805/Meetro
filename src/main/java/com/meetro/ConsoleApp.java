package com.meetro;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * The console screen of Meetro. It only asks questions and prints answers.
 * Name matching, input checks, and building results are in
 * StationMatcher, InputRules, and MeetroService, so a GUI can reuse them.
 */
public class ConsoleApp {

    private static final int STATIONS_PER_LINE = 6;

    /** Thrown when there is no more input (e.g. the input stream ends). */
    private static class InputEndedException extends RuntimeException {
    }

    private final Scanner in;
    private final PrintStream out;
    private final MeetroService service;

    public ConsoleApp(Scanner in, PrintStream out, MeetroService service) {
        this.in = in;
        this.out = out;
        this.service = service;
    }

    /** Runs until the user chooses not to search again, or the input ends. */
    public void run() {
        out.println("===== Welcome to Meetro =====");
        out.println("Stations on the map: " + service.totalStations() + " ("
                + service.stationsWithFacilities() + " have facility data and can be recommended)");
        try {
            do {
                searchOnce();
            } while (askYesNo("\nSearch again? (Y/N): "));
            out.println("Bye!");
        } catch (InputEndedException e) {
            out.println("\nInput ended. Bye!");
        }
    }

    private void searchOnce() {
        int people = askPeople();

        List<String> starts = new ArrayList<>();
        for (int i = 1; i <= people; i++) {
            starts.add(askStation(i));
        }

        String purpose = askPurpose();
        TravelMode mode = askTravelMode();

        printResults(service.search(starts, purpose, mode), purpose);
    }

    private void printResults(List<StationResult> results, String purpose) {
        if (results.isEmpty()) {
            out.println("\nNo station has a place for \"" + purpose + "\" that everyone can reach.");
            out.println("Try another purpose.");
            return;
        }
        out.println("\n===== Recommended stations for " + capitalize(purpose) + " =====");
        for (StationResult r : results) {
            out.println("\n" + r.rank() + ". " + r.station() + "  (score " + r.score() + ")");
            for (int i = 0; i < r.trips().size(); i++) {
                StationResult.Trip trip = r.trips().get(i);
                out.println("   Person " + (i + 1) + " (" + trip.start() + "): "
                        + trip.stops() + " stops, about " + trip.minutes() + " min");
            }
            out.println("   " + capitalize(purpose) + " score: " + r.facilityScore() + " / 5");
        }
        out.println();
        for (String note : service.notes()) {
            out.println("* " + note);
        }
    }

    // ----- Questions: they ask again instead of crashing on bad input -----

    private int askPeople() {
        while (true) {
            Integer people = InputRules.parsePeople(readLine("\nHow many people? ("
                    + InputRules.MIN_PEOPLE + "-" + InputRules.MAX_PEOPLE + "): "));
            if (people != null) {
                return people;
            }
            out.println("  Please enter a number from " + InputRules.MIN_PEOPLE
                    + " to " + InputRules.MAX_PEOPLE + ".");
        }
    }

    private String askStation(int person) {
        StationMatcher matcher = service.matcher();
        while (true) {
            String text = readLine("Person " + person + " starting station (type 'list' to see all): ").trim();
            if (text.isEmpty()) {
                out.println("  Please enter a station name.");
                continue;
            }
            if (text.equalsIgnoreCase("list")) {
                printStationList(matcher.allStations());
                continue;
            }
            String station = matcher.find(text);
            if (station != null) {
                return station;
            }
            List<String> similar = matcher.suggest(text);
            if (similar.isEmpty()) {
                out.println("  Unknown station: \"" + text + "\". Type 'list' to see all stations.");
            } else {
                out.println("  Unknown station: \"" + text + "\". Did you mean: "
                        + String.join(", ", similar) + "?");
            }
        }
    }

    /** Prints the stations a few per line, so the list is easy to read. */
    private void printStationList(List<String> stations) {
        for (int i = 0; i < stations.size(); i += STATIONS_PER_LINE) {
            List<String> line = stations.subList(i, Math.min(i + STATIONS_PER_LINE, stations.size()));
            out.println("  " + String.join(", ", line));
        }
    }

    private String askPurpose() {
        out.println("\nWhat do you want to do?");
        for (int i = 0; i < InputRules.PURPOSES.size(); i++) {
            out.println("  " + (i + 1) + ". " + capitalize(InputRules.PURPOSES.get(i)));
        }
        while (true) {
            String purpose = InputRules.parsePurpose(readLine("Your choice (number or name): "));
            if (purpose != null) {
                return purpose;
            }
            out.println("  Please enter a number from 1 to " + InputRules.PURPOSES.size()
                    + " or a purpose name.");
        }
    }

    private TravelMode askTravelMode() {
        out.println("\nHow should we compare travel?");
        out.println("  1. Fair (default): make the longest trip as short as possible");
        out.println("  2. Total: make everyone's travel added together as small as possible");
        while (true) {
            TravelMode mode = InputRules.parseTravelMode(readLine("Your choice (Enter = 1): "));
            if (mode != null) {
                return mode;
            }
            out.println("  Please enter 1 or 2.");
        }
    }

    private boolean askYesNo(String question) {
        while (true) {
            String text = readLine(question).trim();
            if (text.equalsIgnoreCase("y")) {
                return true;
            }
            if (text.equalsIgnoreCase("n")) {
                return false;
            }
            out.println("  Please enter Y or N.");
        }
    }

    private String readLine(String question) {
        out.print(question);
        if (!in.hasNextLine()) {
            throw new InputEndedException();
        }
        return in.nextLine();
    }

    private static String capitalize(String word) {
        return Character.toUpperCase(word.charAt(0)) + word.substring(1);
    }
}

package com.meetro;

import java.util.List;
import java.util.Locale;

/**
 * Checks the user's answers. Each method returns null when the answer is not valid,
 * so the screen (console or GUI) can decide how to ask again.
 */
public final class InputRules {

    public static final int MIN_PEOPLE = 2;
    public static final int MAX_PEOPLE = 6;

    /** Purposes in menu order (keys match the facility files). */
    public static final List<String> PURPOSES = List.of("food", "cafe", "movie", "karaoke", "study", "walk");

    private InputRules() {
    }

    /** "3" -> 3. Returns null if it is not a number from MIN_PEOPLE to MAX_PEOPLE. */
    public static Integer parsePeople(String text) {
        Integer number = parseInt(text);
        return (number != null && number >= MIN_PEOPLE && number <= MAX_PEOPLE) ? number : null;
    }

    /** "2", "cafe", or "Cafe" -> "cafe". Returns null if it is not a menu number or a purpose name. */
    public static String parsePurpose(String text) {
        String key = text.trim().toLowerCase(Locale.ROOT);
        Integer number = parseInt(key);
        if (number != null) {
            return (number >= 1 && number <= PURPOSES.size()) ? PURPOSES.get(number - 1) : null;
        }
        return PURPOSES.contains(key) ? key : null;
    }

    /** "1" or empty -> LONGEST (default), "2" -> TOTAL. Returns null otherwise. */
    public static TravelMode parseTravelMode(String text) {
        String key = text.trim();
        if (key.isEmpty() || key.equals("1")) {
            return TravelMode.LONGEST;
        }
        return key.equals("2") ? TravelMode.TOTAL : null;
    }

    private static Integer parseInt(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

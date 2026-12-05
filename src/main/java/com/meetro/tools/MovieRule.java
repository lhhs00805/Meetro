package com.meetro.tools;

import java.util.List;
import java.util.Locale;

/**
 * How the movie score is made (#20): a multiplex gives {@code multiplexPoints} and any other
 * cinema gives {@code otherPoints}, added up to at most 5. One multiplex is enough to watch a
 * movie, so it already gives a good score, and small cinemas still count a little.
 *
 * @param multiplexBrands  a cinema whose name has one of these (spaces and case ignored) is a multiplex
 */
public record MovieRule(List<String> multiplexBrands, int multiplexPoints, int otherPoints) {

    public static final int MAX_SCORE = 5;

    public MovieRule {
        multiplexBrands = List.copyOf(multiplexBrands);
    }

    /** "CINE Q 신도림점" and "메가박스중앙(주) 강남" are multiplexes, "씨큐엔(CQN)명동" is not. */
    public boolean isMultiplex(String cinema) {
        String name = simple(cinema);
        return multiplexBrands.stream().anyMatch(brand -> name.contains(simple(brand)));
    }

    public int score(List<String> cinemas) {
        int points = 0;
        for (String cinema : cinemas) {
            points += isMultiplex(cinema) ? multiplexPoints : otherPoints;
        }
        return Math.min(points, MAX_SCORE);
    }

    private static String simple(String text) {
        return text.replaceAll("\\s", "").toLowerCase(Locale.ROOT);
    }
}

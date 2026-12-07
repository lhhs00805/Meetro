package com.meetro;

/**
 * One place that was counted for a facility score, from "places" in a facility file.
 *
 * @param name    the place name, e.g. "어린이대공원" or "CGV 강남"
 * @param type    the purpose it was counted for, e.g. "walk" or "movie"
 * @param size    "big", "small", or "trail", or null if the file does not say
 * @param points  how many points it added to the score, or null if the file does not say.
 *                The points of all places for a purpose add up to the score before the
 *                maximum of 5 is applied.
 */
public record Place(String name, String type, String size, Integer points) {

    /** A place from a hand-made file, without size or points. */
    public Place(String name, String type) {
        this(name, type, null, null);
    }
}

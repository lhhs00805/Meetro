package com.meetro.tools;

/**
 * A Han River park entrance (나들목) and the park it leads to.
 *
 * @param park      the Han River park, e.g. "뚝섬한강공원"
 * @param location  where the entrance is
 */
public record Entrance(String park, GeoPoint location) {
}

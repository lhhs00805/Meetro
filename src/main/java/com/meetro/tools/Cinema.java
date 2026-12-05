package com.meetro.tools;

/**
 * One cinema: the screens at the same point in the license data, grouped together.
 *
 * @param screens how many open screens the cinema has
 */
public record Cinema(String name, int screens, GeoPoint location) {
}

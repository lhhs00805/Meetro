package com.meetro.tools;

import java.util.List;

/**
 * What WalkCounter found near one station.
 *
 * @param bigParks  names of the big parks whose edge is within the distance
 *                  (a name found twice is listed once)
 * @param hanRiver  true if a Han River park entrance is within the distance
 */
public record WalkResult(List<String> bigParks, boolean hanRiver) {

    public WalkResult {
        bigParks = List.copyOf(bigParks);
    }
}

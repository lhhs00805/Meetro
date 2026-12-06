package com.meetro.tools;

import java.util.List;

/**
 * How the walk score is made (#20). Each kind of place counts once, and the points are added
 * up to at most 5:
 * <ul>
 *   <li>a small park (any number of them): {@code smallParkPoints}</li>
 *   <li>a forest trail: {@code trailPoints}</li>
 *   <li>a very big park ({@code bigParkMinArea} ㎡ or more): {@code bigParkPoints}</li>
 *   <li>a Han River park: {@code hanRiverPoints}</li>
 * </ul>
 * People usually walk in one good park instead of moving between parks, so several small
 * parks count like one. Mountains in {@code excludedParks} are not counted, because they are
 * for hiking, not for a walk.
 */
public record WalkRule(double bigParkMinArea, int bigParkPoints, int hanRiverPoints,
                       int trailPoints, int smallParkPoints, List<String> excludedParks) {

    public static final int MAX_SCORE = 5;

    public WalkRule {
        excludedParks = List.copyOf(excludedParks);
        if (bigParkMinArea <= 0) {
            throw new IllegalArgumentException("bigParkMinArea must be more than 0, got " + bigParkMinArea);
        }
    }

    /** True for a mountain we do not count. "초안산<시공원>" matches "초안산". */
    public boolean isExcluded(String park) {
        String key = WalkCounter.sameParkKey(park);
        return excludedParks.stream().anyMatch(name -> WalkCounter.sameParkKey(name).equals(key));
    }

    /** "big", "small", or "trail" (a long path has area 0). */
    public String sizeOf(double area) {
        if (area == 0) {
            return "trail";
        }
        return area >= bigParkMinArea ? "big" : "small";
    }

    public int score(WalkResult result) {
        boolean small = false;
        boolean trail = false;
        boolean big = false;
        for (String park : result.bigParks()) {
            if (isExcluded(park)) {
                continue;
            }
            switch (sizeOf(result.areaOf(park))) {
                case "big" -> big = true;
                case "trail" -> trail = true;
                default -> small = true;
            }
        }
        int points = (small ? smallParkPoints : 0) + (trail ? trailPoints : 0)
                + (big ? bigParkPoints : 0) + (result.hanRiver() ? hanRiverPoints : 0);
        return Math.min(points, MAX_SCORE);
    }
}

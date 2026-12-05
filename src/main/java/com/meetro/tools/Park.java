package com.meetro.tools;

import java.util.List;

/**
 * A park, as a circle or as a path.
 *
 * <p>Most park data has one point and an area, so we treat the park as a circle
 * with the same area (radius = sqrt(area / pi)). Long, narrow parks like forest
 * trails (숲길) are a path of points instead, with radius 0.
 */
public record Park(String name, List<GeoPoint> points, double radius) {

    public Park {
        if (points.isEmpty()) {
            throw new IllegalArgumentException(name + " has no points");
        }
        points = List.copyOf(points);
    }

    /** A park with one center point and an area in square meters. */
    public static Park circle(String name, GeoPoint center, double areaSquareMeters) {
        return new Park(name, List.of(center), Math.sqrt(areaSquareMeters / Math.PI));
    }

    /** A long park given as points along its path. */
    public static Park path(String name, List<GeoPoint> points) {
        return new Park(name, points, 0);
    }

    /** The area in ㎡ of a circle park, and 0 for a path (we do not know a trail's area). */
    public double area() {
        return Math.PI * radius * radius;
    }

    /**
     * Distance in meters from a point to the nearest edge of the park.
     * It is 0 or less if the point is inside the circle.
     * For a path, it is the distance to the nearest part of the lines between
     * the points, so a station beside the middle of a long line also counts.
     */
    public double edgeDistanceFrom(GeoPoint point) {
        if (points.size() == 1) {
            return points.get(0).distanceTo(point) - radius;
        }
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i + 1 < points.size(); i++) {
            nearest = Math.min(nearest, distanceToSegment(point, points.get(i), points.get(i + 1)));
        }
        return nearest - radius;
    }

    /**
     * Distance in meters from p to the line between a and b.
     * Inside a city the map is almost flat, so we put the points on a flat
     * x/y plane in meters around p and use the usual point-to-segment formula.
     */
    static double distanceToSegment(GeoPoint p, GeoPoint a, GeoPoint b) {
        double mPerDegLat = Math.toRadians(1) * GeoPoint.EARTH_RADIUS_M;
        double mPerDegLng = mPerDegLat * Math.cos(Math.toRadians(p.lat()));
        double ax = (a.lng() - p.lng()) * mPerDegLng, ay = (a.lat() - p.lat()) * mPerDegLat;
        double bx = (b.lng() - p.lng()) * mPerDegLng, by = (b.lat() - p.lat()) * mPerDegLat;
        double dx = bx - ax, dy = by - ay;
        double lengthSquared = dx * dx + dy * dy;
        // t is where the nearest point is on the line: 0 = at a, 1 = at b
        double t = lengthSquared == 0 ? 0 : (-ax * dx - ay * dy) / lengthSquared;
        t = Math.max(0, Math.min(1, t));
        double x = ax + t * dx, y = ay + t * dy;
        return Math.sqrt(x * x + y * y);
    }
}

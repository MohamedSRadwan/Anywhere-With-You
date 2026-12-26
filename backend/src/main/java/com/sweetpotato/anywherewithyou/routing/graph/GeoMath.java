package com.sweetpotato.anywherewithyou.routing.graph;

import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;

import java.util.ArrayList;
import java.util.List;

public final class GeoMath {

    private static final double EARTH_RADIUS_METERS = 6_371_000.0;

    /** Vertices closer than this to a slice endpoint (or to each other) are dropped. */
    private static final double VERTEX_TOLERANCE_METERS = 0.01;

    private GeoMath() {
    }

    /**
     * Great-circle distance between two WGS84 points in meters (Haversine formula).
     */
    public static double haversineMeters(GeoPoint a, GeoPoint b) {
        double lat1 = Math.toRadians(a.lat());
        double lat2 = Math.toRadians(b.lat());
        double dLat = lat2 - lat1;
        double dLon = Math.toRadians(b.lon() - a.lon());

        double sinLat = Math.sin(dLat / 2.0);
        double sinLon = Math.sin(dLon / 2.0);

        double h = sinLat * sinLat + Math.cos(lat1) * Math.cos(lat2) * sinLon * sinLon;
        return 2.0 * EARTH_RADIUS_METERS * Math.asin(Math.min(1.0, Math.sqrt(h)));
    }

    /**
     * Point at the given fraction of the polyline's arc length. Fractions outside [0, 1] are clamped.
     */
    public static GeoPoint interpolateAlongPolyline(List<GeoPoint> points, double fraction) {
        if (points.size() == 1 || fraction <= 0.0) return points.get(0);
        if (fraction >= 1.0) return points.get(points.size() - 1);

        double[] cumulative = cumulativeMeters(points);
        return pointAt(points, cumulative, fraction * cumulative[cumulative.length - 1]);
    }

    /**
     * The part of the polyline between two arc-length fractions: the interpolated start,
     * every original vertex strictly between, and the interpolated end.
     * Fractions are clamped to [0, 1]. A zero-length slice is a single point.
     * For the opposite direction, call {@code reversed()} on the result.
     *
     * @return an immutable list
     * @throws IllegalArgumentException if the polyline is empty or fromFraction > toFraction
     */
    public static List<GeoPoint> slicePolyline(List<GeoPoint> points, double fromFraction, double toFraction) {
        if (points.isEmpty() || !(fromFraction <= toFraction)) {
            throw new IllegalArgumentException(
                    "Invalid slice [" + fromFraction + ", " + toFraction + "] of " + points.size() + " points");
        }

        double[] cumulative = cumulativeMeters(points);
        double total = cumulative[cumulative.length - 1];
        double start = Math.clamp(fromFraction, 0.0, 1.0) * total;
        double end = Math.clamp(toFraction, 0.0, 1.0) * total;

        List<GeoPoint> slice = new ArrayList<>();
        slice.add(interpolateAlongPolyline(points, fromFraction));
        if (end - start <= VERTEX_TOLERANCE_METERS) return List.copyOf(slice);

        double last = start;
        for (int i = 1; i < points.size() - 1; i++) {
            if (cumulative[i] - last > VERTEX_TOLERANCE_METERS
                    && end - cumulative[i] > VERTEX_TOLERANCE_METERS) {
                slice.add(points.get(i));
                last = cumulative[i];
            }
        }

        slice.add(interpolateAlongPolyline(points, toFraction));
        return List.copyOf(slice);
    }

    /** cumulative[i] is the arc length from the first point to point i. */
    private static double[] cumulativeMeters(List<GeoPoint> points) {
        double[] cumulative = new double[points.size()];
        for (int i = 1; i < cumulative.length; i++) {
            cumulative[i] = cumulative[i - 1] + haversineMeters(points.get(i - 1), points.get(i));
        }
        return cumulative;
    }

    private static GeoPoint pointAt(List<GeoPoint> points, double[] cumulative, double target) {
        for (int i = 1; i < cumulative.length; i++) {
            double length = cumulative[i] - cumulative[i - 1];
            if (cumulative[i] >= target && length > 0.0) {
                double t = (target - cumulative[i - 1]) / length;
                GeoPoint a = points.get(i - 1);
                GeoPoint b = points.get(i);
                return new GeoPoint(
                        a.lat() + t * (b.lat() - a.lat()),
                        a.lon() + t * (b.lon() - a.lon()));
            }
        }
        // Reached only if every segment has zero length.
        return points.get(points.size() - 1);
    }

}
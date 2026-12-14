package com.sweetpotato.anywherewithyou.routing.graph;

import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;

import java.util.List;

public final class GeoMath {

    private static final double EARTH_RADIUS_METERS = 6_371_000.0;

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

    public static GeoPoint interpolateAlongPolyline(List<GeoPoint> points, double fraction) {
        if (points.size() == 1 || fraction <= 0.0) return points.get(0);
        if (fraction >= 1.0) return points.get(points.size() - 1);

        double totalMeters = 0.0;
        double[] segLengths = new double[points.size() - 1];
        for (int i = 0; i < points.size() - 1; i++) {
            segLengths[i] = haversineMeters(points.get(i), points.get(i + 1));
            totalMeters += segLengths[i];
        }

        if (totalMeters == 0.0) return points.get(0);

        double target = fraction * totalMeters;
        double walked = 0.0;

        for (int i = 0; i < segLengths.length; i++) {
            double segLen = segLengths[i];
            if (walked + segLen >= target && segLen > 0.0) {
                double localT = (target - walked) / segLen;
                GeoPoint a = points.get(i);
                GeoPoint b = points.get(i + 1);
                return new GeoPoint(
                        a.lat() + localT * (b.lat() - a.lat()),
                        a.lon() + localT * (b.lon() - a.lon()));
            }
            walked += segLen;
        }

        return points.get(points.size() - 1);
    }

}
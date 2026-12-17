package com.sweetpotato.anywherewithyou.routing.landmark;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;
import com.sweetpotato.anywherewithyou.routing.model.Landmark;


@Service
public class LandmarkService {

    static final String NEAREST_LANDMARK_SQL = """
            WITH q AS (
                SELECT ST_SetSRID(ST_MakePoint(?, ?), 4326) AS pt
            )
            SELECT l.name_en, l.name_ar, l.category,
                   ST_Distance(CAST(l.location AS geography), CAST(q.pt AS geography)) AS distance_m
            FROM q
            JOIN landmarks l ON l.location && ST_Expand(q.pt, ?)
            WHERE ST_DWithin(CAST(l.location AS geography), CAST(q.pt AS geography), ?)
            ORDER BY distance_m, l.id
            LIMIT 1
            """;

    /**
     * Degrees of longitude are shorter than degrees of latitude, and 60 km per degree
     * is below the length of one at any latitude up to about 57 degrees, so this box
     * is never too small for Egypt. Being larger than needed only costs a few extra
     * candidates for the exact test.
     */
    private static final double METERS_PER_DEGREE_LOWER_BOUND = 60_000.0;

    private final JdbcTemplate jdbc;
    private final double radiusMeters;

    public LandmarkService(JdbcTemplate jdbc,
                           @Value("${routing.landmark.radius-meters:150}") double radiusMeters) {
        if (!(radiusMeters > 0.0) || Double.isInfinite(radiusMeters)) {
            throw new IllegalStateException(
                    "routing.landmark.radius-meters must be positive but was " + radiusMeters);
        }
        this.jdbc = jdbc;
        this.radiusMeters = radiusMeters;
    }

    /** The nearest landmark within the radius, or empty when there is none. */
    public Optional<Landmark> nearest(GeoPoint point) {
        List<Landmark> found = jdbc.query(
                NEAREST_LANDMARK_SQL,
                (rs, rowNum) -> new Landmark(rs.getString("name_en"), rs.getString("name_ar"),
                        rs.getString("category"), rs.getDouble("distance_m")),
                point.lon(), point.lat(), radiusMeters / METERS_PER_DEGREE_LOWER_BOUND, radiusMeters);
        return found.stream().findFirst();
    }

    /** One lookup per distinct point. Points with no landmark are left out of the map. */
    public Map<GeoPoint, Landmark> nearestAll(Collection<GeoPoint> points) {
        Map<GeoPoint, Landmark> landmarks = new HashMap<>();
        for (GeoPoint point : points) {
            if (!landmarks.containsKey(point)) {
                nearest(point).ifPresent(landmark -> landmarks.put(point, landmark));
            }
        }
        return landmarks;
    }
}

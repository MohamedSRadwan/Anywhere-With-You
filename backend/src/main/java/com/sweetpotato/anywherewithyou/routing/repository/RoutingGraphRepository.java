package com.sweetpotato.anywherewithyou.routing.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.sweetpotato.anywherewithyou.routing.graph.RoutingGraphBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.sweetpotato.anywherewithyou.routing.model.GeoJsonLineString;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;

/**
 * Reads the road network and the active route revisions from the database.
 * It only runs SQL and maps rows to plain records; all graph logic lives in
 * {@link RoutingGraphBuilder}.
 */
@Repository
public class RoutingGraphRepository {

    /** A row of {@code road_nodes}. */
    public record JunctionRow(long dbId, GeoPoint point) {}

    /** A row of {@code road_segments}, with its geometry already parsed. */
    public record SegmentRow(
            long id,
            long fromNodeDbId,
            long toNodeDbId,
            int lengthM,
            List<GeoPoint> polyline) {}

    /** One active route revision joined with its vehicle type. */
    public record RevisionRow(
            long id,
            String titleEn,
            String titleAr,
            String vehicleCode,
            String vehicleNameEn,
            String vehicleNameAr,
            String vehicleColor,
            BigDecimal fare,
            int durationMin,
            int lengthM) {}

    /** A row of {@code route_revision_segments}. */
    public record RevisionSegmentRow(
            long revisionId,
            long segmentId,
            boolean reversed,
            double fromFraction,
            double toFraction) {}

    /** Everything the street layer is built from. */
    public record RoadData(List<JunctionRow> junctions, List<SegmentRow> segments) {}

    /** Everything the ride layer is built from. Segment lists are in travel order. */
    public record RideData(
            List<RevisionRow> revisions,
            Map<Long, List<RevisionSegmentRow>> segmentsByRevision) {}

    private final JdbcTemplate jdbc;

    public RoutingGraphRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public RoadData loadRoads() {
        return new RoadData(loadJunctions(), loadSegments());
    }

    public RideData loadRides() {
        return new RideData(loadActiveRevisions(), loadRevisionSegments());
    }

    private List<JunctionRow> loadJunctions() {
        return jdbc.query(
                "SELECT id, ST_Y(geom) AS lat, ST_X(geom) AS lon FROM road_nodes ORDER BY id",
                (rs, rowNum) -> new JunctionRow(
                        rs.getLong("id"),
                        new GeoPoint(rs.getDouble("lat"), rs.getDouble("lon"))));
    }

    private List<SegmentRow> loadSegments() {
        return jdbc.query(
                """
                SELECT id, from_node_id, to_node_id, length_m,
                       ST_AsGeoJSON(geom, 6) AS geom_json
                FROM road_segments
                """,
                (rs, rowNum) -> new SegmentRow(
                        rs.getLong("id"),
                        rs.getLong("from_node_id"),
                        rs.getLong("to_node_id"),
                        rs.getInt("length_m"),
                        GeoJsonLineString.parse(rs.getString("geom_json"))));
    }

    /**
     * A revision is active when its route is not archived, it is approved, its path
     * has been map-matched to road segments, and its duration and length are positive.
     */
    private List<RevisionRow> loadActiveRevisions() {
        Map<Long, RevisionRow> revisions = new LinkedHashMap<>();
        jdbc.query(
                """
                SELECT rv.id, rv.title_en, rv.title_ar,
                       vt.code, vt.name_en, vt.name_ar, vt.color,
                       rv.fare, rv.duration_min, rv.length_m
                FROM routes r
                JOIN route_revisions rv ON rv.id = r.current_revision_id
                JOIN vehicle_types vt ON vt.id = rv.vehicle_type_id
                WHERE r.archived_at IS NULL
                  AND rv.status = 'APPROVED'
                  AND rv.segments_matched_at IS NOT NULL
                  AND rv.duration_min > 0
                  AND rv.length_m > 0
                """,
                rs -> {
                    RevisionRow rev = new RevisionRow(
                            rs.getLong("id"),
                            rs.getString("title_en"),
                            rs.getString("title_ar"),
                            rs.getString("code"),
                            rs.getString("name_en"),
                            rs.getString("name_ar"),
                            rs.getString("color"),
                            rs.getBigDecimal("fare"),
                            rs.getInt("duration_min"),
                            rs.getInt("length_m"));
                    revisions.put(rev.id(), rev);
                });
        return new ArrayList<>(revisions.values());
    }

    /** Same active filters as {@link #loadActiveRevisions()}; rows come back in travel order. */
    private Map<Long, List<RevisionSegmentRow>> loadRevisionSegments() {
        Map<Long, List<RevisionSegmentRow>> segmentsByRevision = new HashMap<>();
        jdbc.query(
                """
                SELECT rrs.revision_id, rrs.segment_id, rrs.reversed,
                       rrs.from_fraction, rrs.to_fraction
                FROM route_revision_segments rrs
                JOIN route_revisions rv ON rv.id = rrs.revision_id
                JOIN routes r ON r.current_revision_id = rv.id
                WHERE r.archived_at IS NULL
                  AND rv.status = 'APPROVED'
                  AND rv.segments_matched_at IS NOT NULL
                ORDER BY rrs.revision_id, rrs.seq
                """,
                rs -> {
                    long revId = rs.getLong("revision_id");
                    segmentsByRevision
                            .computeIfAbsent(revId, k -> new ArrayList<>())
                            .add(new RevisionSegmentRow(
                                    revId,
                                    rs.getLong("segment_id"),
                                    rs.getBoolean("reversed"),
                                    rs.getDouble("from_fraction"),
                                    rs.getDouble("to_fraction")));
                });
        return segmentsByRevision;
    }
}

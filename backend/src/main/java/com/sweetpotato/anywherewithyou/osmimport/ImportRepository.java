package com.sweetpotato.anywherewithyou.osmimport;

import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ParameterizedPreparedStatementSetter;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Repository
public class ImportRepository {

    private static final int BATCH_SIZE = 1000;
    private static final int NAME_MAX = 200;

    public record StaleSegment(long id, long roadOsmId, Long fromOsmNode, Long toOsmNode, int pieceIdx) {}

    public record PersistResult(
            int nodesUpserted,
            int roadsInserted,
            int roadsUpdated,
            int segmentsInserted,
            int segmentsUpdated,
            List<StaleSegment> staleSegments) {}

    private record SegmentKey(long roadId, long fromOsmNode, long toOsmNode, int pieceIdx) {}

    private record ExistingSegment(long id, long roadId, Long fromOsmNode, Long toOsmNode, int pieceIdx, int seq) {}

    private record SegmentRow(
            long roadId, int seq, long fromNodeId, long toNodeId,
            long fromOsmNode, long toOsmNode, int pieceIdx, String wkt) {}

    private static final String UPSERT_NODE = """
            INSERT INTO road_nodes (osm_node_id, geom)
            VALUES (?, ST_SetSRID(ST_MakePoint(?, ?), 4326))
            ON CONFLICT (osm_node_id) DO UPDATE SET geom = EXCLUDED.geom
            """;

    private static final String UPSERT_ROAD = """
            INSERT INTO roads (osm_id, name_en, name_ar, type, oneway, walk_access, ride_access, geom)
            VALUES (?, ?, ?, ?, ?, ?, ?, ST_SetSRID(ST_GeomFromText(?), 4326))
            ON CONFLICT (osm_id) DO UPDATE SET
                name_en     = EXCLUDED.name_en,
                name_ar     = EXCLUDED.name_ar,
                type        = EXCLUDED.type,
                oneway      = EXCLUDED.oneway,
                walk_access = EXCLUDED.walk_access,
                ride_access = EXCLUDED.ride_access,
                geom        = EXCLUDED.geom
            """;

    private static final String UPSERT_SEGMENT = """
            INSERT INTO road_segments
                (road_id, seq, from_node_id, to_node_id, from_osm_node, to_osm_node, piece_idx, geom)
            VALUES (?, ?, ?, ?, ?, ?, ?, ST_SetSRID(ST_GeomFromText(?), 4326))
            ON CONFLICT (road_id, from_osm_node, to_osm_node, piece_idx) DO UPDATE SET
                from_node_id = EXCLUDED.from_node_id,
                to_node_id   = EXCLUDED.to_node_id,
                geom         = EXCLUDED.geom
            """;

    private final JdbcTemplate jdbc;
    private final TransactionTemplate tx;

    public ImportRepository(JdbcTemplate jdbc, PlatformTransactionManager transactionManager) {
        this.jdbc = jdbc;
        this.tx = new TransactionTemplate(transactionManager);
    }

    public PersistResult persist(ImportPlan plan) {
        return tx.execute(status -> write(plan));
    }

    private PersistResult write(ImportPlan plan) {
        Set<Long> existingRoadOsmIds = new HashSet<>(jdbc.queryForList("SELECT osm_id FROM roads", Long.class));

        int nodes = batch(UPSERT_NODE, plan.nodes(), (ps, n) -> {
            ps.setLong(1, n.osmNodeId());
            ps.setDouble(2, n.lon());
            ps.setDouble(3, n.lat());
        });

        int roadsUpdated = 0;
        for (ImportPlan.RoadRecord r : plan.roads()) {
            if (existingRoadOsmIds.contains(r.osmId())) roadsUpdated++;
        }
        int roadsInserted = plan.roads().size() - roadsUpdated;

        batch(UPSERT_ROAD, plan.roads(), (ps, r) -> {
            ps.setLong(1, r.osmId());
            ps.setObject(2, truncate(r.nameEn() != null ? r.nameEn() : (r.nameAr() == null ? r.name() : null)), Types.VARCHAR);
            ps.setObject(3, truncate(r.nameAr()), Types.VARCHAR);
            ps.setString(4, r.type().name());
            ps.setBoolean(5, r.oneway());
            ps.setBoolean(6, r.walk());
            ps.setBoolean(7, r.ride());
            ps.setString(8, r.wkt());
        });

        Map<Long, Long> roadIdByOsmId = idMap("SELECT osm_id, id FROM roads");
        Map<Long, Long> nodeIdByOsmId = idMap("SELECT osm_node_id, id FROM road_nodes");

        Set<Long> importedRoadIds = new HashSet<>();
        Map<Long, Long> roadOsmIdById = new HashMap<>();
        for (ImportPlan.RoadRecord r : plan.roads()) {
            long id = roadIdByOsmId.get(r.osmId());
            importedRoadIds.add(id);
            roadOsmIdById.put(id, r.osmId());
        }

        List<ExistingSegment> existingRows = new ArrayList<>();
        jdbc.query(
                "SELECT id, road_id, from_osm_node, to_osm_node, piece_idx, seq FROM road_segments",
                rs -> {
                    long roadId = rs.getLong("road_id");
                    if (importedRoadIds.contains(roadId)) {
                        existingRows.add(new ExistingSegment(
                                rs.getLong("id"), roadId,
                                rs.getObject("from_osm_node", Long.class),
                                rs.getObject("to_osm_node", Long.class),
                                rs.getInt("piece_idx"), rs.getInt("seq")));
                    }
                });

        Map<SegmentKey, ExistingSegment> known = new HashMap<>();
        Map<Long, Integer> nextSeq = new HashMap<>();
        for (ExistingSegment e : existingRows) {
            nextSeq.merge(e.roadId(), e.seq() + 1, Math::max);
            if (e.fromOsmNode() != null && e.toOsmNode() != null) {
                known.put(new SegmentKey(e.roadId(), e.fromOsmNode(), e.toOsmNode(), e.pieceIdx()), e);
            }
        }

        Set<SegmentKey> planKeys = new HashSet<>();
        List<SegmentRow> rows = new ArrayList<>(plan.segments().size());
        int segmentsInserted = 0;
        int segmentsUpdated = 0;
        for (ImportPlan.SegmentRecord s : plan.segments()) {
            Long roadId = roadIdByOsmId.get(s.roadOsmId());
            Long fromId = nodeIdByOsmId.get(s.fromOsmNode());
            Long toId = nodeIdByOsmId.get(s.toOsmNode());
            if (roadId == null || fromId == null || toId == null) {
                throw new IllegalStateException("Segment references unknown road or node: " + s);
            }
            SegmentKey key = new SegmentKey(roadId, s.fromOsmNode(), s.toOsmNode(), s.pieceIdx());
            planKeys.add(key);
            ExistingSegment current = known.get(key);
            int seq;
            if (current != null) {
                seq = current.seq();
                segmentsUpdated++;
            } else {
                seq = nextSeq.merge(roadId, 1, Integer::sum) - 1;
                known.put(key, new ExistingSegment(-1, roadId, s.fromOsmNode(), s.toOsmNode(), s.pieceIdx(), seq));
                segmentsInserted++;
            }
            rows.add(new SegmentRow(roadId, seq, fromId, toId, s.fromOsmNode(), s.toOsmNode(), s.pieceIdx(), s.wkt()));
        }

        batch(UPSERT_SEGMENT, rows, (ps, r) -> {
            ps.setLong(1, r.roadId());
            ps.setInt(2, r.seq());
            ps.setLong(3, r.fromNodeId());
            ps.setLong(4, r.toNodeId());
            ps.setLong(5, r.fromOsmNode());
            ps.setLong(6, r.toOsmNode());
            ps.setInt(7, r.pieceIdx());
            ps.setString(8, r.wkt());
        });

        List<StaleSegment> stale = new ArrayList<>();
        for (ExistingSegment e : existingRows) {
            boolean keyed = e.fromOsmNode() != null && e.toOsmNode() != null;
            if (!keyed || !planKeys.contains(new SegmentKey(e.roadId(), e.fromOsmNode(), e.toOsmNode(), e.pieceIdx()))) {
                stale.add(new StaleSegment(
                        e.id(), roadOsmIdById.get(e.roadId()), e.fromOsmNode(), e.toOsmNode(), e.pieceIdx()));
            }
        }

        return new PersistResult(nodes, roadsInserted, roadsUpdated, segmentsInserted, segmentsUpdated, stale);
    }

    private <T> int batch(String sql, List<T> items, ParameterizedPreparedStatementSetter<T> setter) {
        if (!items.isEmpty()) {
            jdbc.batchUpdate(sql, items, BATCH_SIZE, setter);
        }
        return items.size();
    }

    private Map<Long, Long> idMap(String sql) {
        Map<Long, Long> map = new HashMap<>();
        jdbc.query(sql, rs -> {
            map.put(rs.getLong(1), rs.getLong(2));
        });
        return map;
    }

    private static String truncate(String s) {
        return s == null || s.length() <= NAME_MAX ? s : s.substring(0, NAME_MAX);
    }
}
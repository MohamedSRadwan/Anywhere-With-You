package com.sweetpotato.anywherewithyou.osmimport;

import com.sweetpotato.anywherewithyou.osmimport.ImportPlan.NodeRecord;
import com.sweetpotato.anywherewithyou.osmimport.ImportPlan.RoadRecord;
import com.sweetpotato.anywherewithyou.osmimport.ImportPlan.SegmentRecord;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.TreeMap;

public final class ImportPlanner {

    private record Kept(OsmWay way, RoadFlags flags) {
    }

    private ImportPlanner() {
    }

    public static ImportPlan plan(InputStream in) {
        OsmXmlReader.Data data = OsmXmlReader.read(in);
        Map<Long, double[]> coords = data.nodes();
        Map<String, Integer> skipped = new TreeMap<>(data.skipped());

        List<Kept> kept = new ArrayList<>();
        for (OsmWay way : data.ways()) {
            String reason = OsmTagMapper.skipReason(way.tags());
            Optional<RoadFlags> flags = reason == null ? OsmTagMapper.map(way.tags()) : Optional.empty();
            if (reason == null && flags.isEmpty()) {
                reason = "unsupported_or_no_access";
            }
            long[] ids = dedupe(way.nodeIds());
            if (reason == null && ids.length < 2) {
                reason = "degenerate";
            }
            if (reason != null) {
                skipped.merge(reason, 1, Integer::sum);
                continue;
            }
            kept.add(new Kept(new OsmWay(way.id(), ids, way.tags()), flags.get()));
        }

        WayCutter cutter = new WayCutter(kept.stream().map(Kept::way).toList());
        List<RoadRecord> roads = new ArrayList<>();
        List<SegmentRecord> segments = new ArrayList<>();
        Map<Long, NodeRecord> nodes = new LinkedHashMap<>();
        Map<RoadType, Integer> byType = new EnumMap<>(RoadType.class);
        int walkOnly = 0;
        int rideOnly = 0;
        int both = 0;
        int zeroLength = 0;

        for (Kept k : kept) {
            List<SegmentRecord> mine = new ArrayList<>();
            for (WayCutter.Piece piece : cutter.cut(k.way())) {
                if (isZeroLength(piece.nodeIds(), coords)) {
                    zeroLength++;
                } else {
                    mine.add(new SegmentRecord(k.way().id(), piece.fromNode(), piece.toNode(), piece.pieceIdx(),
                            wkt(piece.nodeIds(), coords)));
                }
            }
            if (mine.isEmpty()) {
                skipped.merge("no_segments", 1, Integer::sum);
                continue;
            }
            RoadFlags f = k.flags();
            roads.add(new RoadRecord(k.way().id(), f.type(), f.walk(), f.ride(), f.oneway(), f.name(), f.nameEn(),
                    f.nameAr(), wkt(k.way().nodeIds(), coords)));
            for (SegmentRecord s : mine) {
                segments.add(s);
                addNode(nodes, s.fromOsmNode(), coords);
                addNode(nodes, s.toOsmNode(), coords);
                byType.merge(f.type(), 1, Integer::sum);
                if (f.walk() && f.ride()) {
                    both++;
                } else if (f.walk()) {
                    walkOnly++;
                } else {
                    rideOnly++;
                }
            }
        }

        ImportStats stats = new ImportStats(data.waysRead(), roads.size(), skipped, byType, walkOnly, rideOnly, both,
                zeroLength);
        return new ImportPlan(roads, segments, new ArrayList<>(nodes.values()), stats);
    }

    private static long[] dedupe(long[] ids) {
        long[] out = new long[ids.length];
        int n = 0;
        for (long id : ids) {
            if (n == 0 || out[n - 1] != id) {
                out[n++] = id;
            }
        }
        return Arrays.copyOf(out, n);
    }

    private static boolean isZeroLength(long[] ids, Map<Long, double[]> coords) {
        double[] first = coords.get(ids[0]);
        for (long id : ids) {
            double[] c = coords.get(id);
            if (c[0] != first[0] || c[1] != first[1]) {
                return false;
            }
        }
        return true;
    }

    private static String wkt(long[] ids, Map<Long, double[]> coords) {
        StringJoiner joiner = new StringJoiner(", ", "LINESTRING(", ")");
        for (long id : ids) {
            double[] c = coords.get(id);
            joiner.add(c[1] + " " + c[0]);
        }
        return joiner.toString();
    }

    private static void addNode(Map<Long, NodeRecord> nodes, long id, Map<Long, double[]> coords) {
        nodes.computeIfAbsent(id, key -> {
            double[] c = coords.get(key);
            return new NodeRecord(key, c[0], c[1]);
        });
    }
}

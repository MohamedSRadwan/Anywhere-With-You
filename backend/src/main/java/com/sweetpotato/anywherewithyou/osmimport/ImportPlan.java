package com.sweetpotato.anywherewithyou.osmimport;

import java.util.List;

public record ImportPlan(List<RoadRecord> roads, List<SegmentRecord> segments, List<NodeRecord> nodes, ImportStats stats) {

    public record RoadRecord(long osmId, RoadType type, boolean walk, boolean ride, boolean oneway,
                             String name, String nameEn, String nameAr, String wkt) {
    }

    public record SegmentRecord(long roadOsmId, long fromOsmNode, long toOsmNode, int pieceIdx, String wkt) {
    }

    public record NodeRecord(long osmNodeId, double lat, double lon) {
    }
}

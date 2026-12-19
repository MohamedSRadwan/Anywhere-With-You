package com.sweetpotato.anywherewithyou.osmimport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sweetpotato.anywherewithyou.osmimport.ImportPlan.NodeRecord;
import com.sweetpotato.anywherewithyou.osmimport.ImportPlan.RoadRecord;
import com.sweetpotato.anywherewithyou.osmimport.ImportPlan.SegmentRecord;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class ImportPlannerTest {

    private static final String XML = """
            <osm>
              <node id="1" lat="31.0" lon="29.90"/>
              <node id="2" lat="31.0" lon="29.91"/>
              <node id="3" lat="31.0" lon="29.92"/>
              <node id="4" lat="31.0" lon="29.93"/>
              <node id="5" lat="31.0" lon="29.94"/>
              <node id="6" lat="31.01" lon="29.92"/>
              <node id="7" lat="30.995" lon="29.915"/>
              <node id="8" lat="31.005" lon="29.915"/>
              <node id="9" lat="30.9" lon="29.90"/>
              <node id="10" lat="30.9" lon="29.95"/>
              <way id="10"><nd ref="1"/><nd ref="2"/><nd ref="3"/><nd ref="4"/><nd ref="5"/>
                <tag k="highway" v="residential"/></way>
              <way id="20"><nd ref="3"/><nd ref="6"/><tag k="highway" v="footway"/></way>
              <way id="30"><nd ref="7"/><nd ref="8"/><tag k="highway" v="footway"/><tag k="bridge" v="yes"/></way>
              <way id="40"><nd ref="9"/><nd ref="10"/><tag k="highway" v="motorway"/></way>
              <way id="50"><nd ref="1"/><nd ref="2"/><tag k="highway" v="platform"/></way>
            </osm>
            """;

    static ImportPlan plan(String xml) {
        return ImportPlanner.plan(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
    }

    static Set<Long> nodesOf(List<SegmentRecord> segments) {
        return segments.stream().flatMap(s -> java.util.stream.Stream.of(s.fromOsmNode(), s.toOsmNode()))
                .collect(Collectors.toSet());
    }

    @Test
    void buildsNetworkFromRoadFootwayBridgeAndMotorway() {
        ImportPlan plan = plan(XML);

        Map<Long, RoadRecord> roads = plan.roads().stream().collect(Collectors.toMap(RoadRecord::osmId, r -> r));
        assertEquals(Set.of(10L, 20L, 30L, 40L), roads.keySet());
        assertEquals(RoadType.FOOTBRIDGE, roads.get(30L).type());
        assertFalse(roads.get(40L).walk());
        assertTrue(roads.get(40L).ride());
        assertEquals(RoadType.FOOTWAY, roads.get(20L).type());
        assertFalse(roads.get(20L).ride());

        assertEquals(5, plan.segments().size());
        List<SegmentRecord> roadSegments = plan.segments().stream().filter(s -> s.roadOsmId() == 10).toList();
        assertEquals(2, roadSegments.size());
        assertEquals("LINESTRING(29.9 31.0, 29.91 31.0, 29.92 31.0)", roadSegments.get(0).wkt());
        assertEquals(3L, roadSegments.get(0).toOsmNode());
        assertEquals(3L, roadSegments.get(1).fromOsmNode());

        Set<Long> footway = nodesOf(plan.segments().stream().filter(s -> s.roadOsmId() == 20).toList());
        assertTrue(footway.contains(3L));

        Set<Long> bridge = nodesOf(plan.segments().stream().filter(s -> s.roadOsmId() == 30).toList());
        Set<Long> others = nodesOf(plan.segments().stream().filter(s -> s.roadOsmId() != 30).toList());
        assertTrue(Collections.disjoint(bridge, others));

        assertEquals(Set.of(1L, 3L, 5L, 6L, 7L, 8L, 9L, 10L),
                plan.nodes().stream().map(NodeRecord::osmNodeId).collect(Collectors.toSet()));
    }

    @Test
    void reportsStats() {
        ImportStats stats = plan(XML).stats();
        assertEquals(5, stats.waysRead());
        assertEquals(4, stats.waysKept());
        assertEquals(Map.of("platform", 1), stats.skippedByReason());
        assertEquals(Map.of(RoadType.RESIDENTIAL, 2, RoadType.FOOTWAY, 1, RoadType.FOOTBRIDGE, 1, RoadType.MOTORWAY, 1),
                stats.segmentsByType());
        assertEquals(2, stats.bothSegments());
        assertEquals(2, stats.walkOnlySegments());
        assertEquals(1, stats.rideOnlySegments());
        assertEquals(0, stats.droppedZeroLengthPieces());
    }

    @Test
    void dropsZeroLengthAndDuplicateConsecutiveNodes() {
        ImportPlan plan = plan("""
                <osm>
                  <node id="1" lat="31.0" lon="29.9"/>
                  <node id="2" lat="31.0" lon="29.9"/>
                  <node id="3" lat="31.0" lon="29.91"/>
                  <way id="10"><nd ref="1"/><nd ref="2"/><tag k="highway" v="residential"/></way>
                  <way id="11"><nd ref="1"/><nd ref="1"/><nd ref="3"/><tag k="highway" v="residential"/></way>
                </osm>
                """);
        assertEquals(1, plan.roads().size());
        assertEquals("LINESTRING(29.9 31.0, 29.91 31.0)", plan.roads().get(0).wkt());
        assertEquals(1, plan.stats().droppedZeroLengthPieces());
        assertEquals(Map.of("no_segments", 1), plan.stats().skippedByReason());
    }
}

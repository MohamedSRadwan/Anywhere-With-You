package com.sweetpotato.anywherewithyou.osmimport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class WalkComponentReporterTest {

    private static final String XML = """
            <osm>
              <node id="1" lat="31.00" lon="29.90"/>
              <node id="2" lat="31.00" lon="29.91"/>
              <node id="3" lat="31.00" lon="29.92"/>
              <node id="4" lat="31.00" lon="29.93"/>
              <node id="10" lat="31.10" lon="29.90"/>
              <node id="11" lat="31.10" lon="29.91"/>
              <node id="20" lat="31.20" lon="29.90"/>
              <node id="21" lat="31.20" lon="29.91"/>
              <way id="10"><nd ref="1"/><nd ref="2"/><nd ref="3"/><tag k="highway" v="footway"/></way>
              <way id="11"><nd ref="3"/><nd ref="4"/><tag k="highway" v="residential"/></way>
              <way id="12"><nd ref="10"/><nd ref="11"/><tag k="highway" v="footway"/></way>
              <way id="13"><nd ref="20"/><nd ref="21"/><tag k="highway" v="motorway"/></way>
            </osm>
            """;

    @Test
    void reportsStrayFootwayIslandOnly() {
        ImportPlan plan = ImportPlanner.plan(new ByteArrayInputStream(XML.getBytes(StandardCharsets.UTF_8)));
        List<WalkComponentReporter.Component> small = WalkComponentReporter.report(plan, 2);
        assertEquals(1, small.size());
        assertEquals(List.of(12L), small.get(0).wayIds());
        assertEquals(1, small.get(0).segmentCount());
        assertEquals(31.10, small.get(0).lat());
        assertEquals(29.90, small.get(0).lon());
    }

    @Test
    void connectedMainNetworkIsNotReported() {
        ImportPlan plan = ImportPlanner.plan(new ByteArrayInputStream(XML.getBytes(StandardCharsets.UTF_8)));
        assertEquals(List.of(), WalkComponentReporter.report(plan, 1));
    }
}

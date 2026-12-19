package com.sweetpotato.anywherewithyou.osmimport;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OsmXmlReaderTest {

    private static final String NODES = """
            <osm>
              <node id="1" lat="31.0" lon="29.9"/>
              <node id="2" lat="31.1" lon="29.9"/>
              <node id="3" lat="31.2" lon="29.9"/>
              <node id="4" lat="31.3" lon="29.9"/>
            """;

    static OsmXmlReader.Data read(String body) {
        String xml = NODES + body + "</osm>";
        return OsmXmlReader.read(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void skipsAreasAndKeepsOnlyReferencedNodes() {
        var data = read("""
                <way id="10"><nd ref="1"/><nd ref="2"/><tag k="highway" v="footway"/><tag k="area" v="yes"/></way>
                <way id="11"><nd ref="1"/><nd ref="2"/><tag k="highway" v="residential"/></way>
                <way id="12"><nd ref="1"/><nd ref="2"/><tag k="building" v="yes"/></way>
                """);
        assertEquals(2, data.waysRead());
        assertEquals(1, data.ways().size());
        assertEquals(11, data.ways().get(0).id());
        assertEquals(Map.of("area", 1), data.skipped());
        assertEquals(Set.of(1L, 2L), data.nodes().keySet());
    }

    @Test
    void skipsWaysWithMissingNodes() {
        var data = read("""
                <way id="10"><nd ref="1"/><nd ref="99"/><tag k="highway" v="residential"/></way>
                <way id="11"><nd ref="1"/><nd ref="99"/><nd ref="2"/><tag k="highway" v="residential"/></way>
                """);
        assertEquals(Map.of("missing_nodes", 1), data.skipped());
        assertEquals(1, data.ways().size());
        assertArrayEquals(new long[]{1, 2}, data.ways().get(0).nodeIds());
    }

    @Test
    void reversesOnewayMinusOne() {
        var data = read("""
                <way id="10"><nd ref="1"/><nd ref="2"/><nd ref="3"/>
                  <tag k="highway" v="residential"/><tag k="oneway" v="-1"/></way>
                """);
        assertArrayEquals(new long[]{3, 2, 1}, data.ways().get(0).nodeIds());
    }
}

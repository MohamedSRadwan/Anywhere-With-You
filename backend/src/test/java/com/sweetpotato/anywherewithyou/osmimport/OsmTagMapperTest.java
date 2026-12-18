package com.sweetpotato.anywherewithyou.osmimport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OsmTagMapperTest {

    static Map<String, String> tags(String spec) {
        Map<String, String> m = new HashMap<>();
        for (String kv : spec.split(";")) {
            String[] p = kv.split("=", 2);
            m.put(p[0], p[1]);
        }
        return m;
    }

    static RoadFlags flags(String spec) {
        return OsmTagMapper.map(tags(spec)).orElseThrow();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            highway=motorway | MOTORWAY | false | true
            highway=motorway_link | MOTORWAY | false | true
            highway=trunk | TRUNK | true | true
            highway=trunk_link | TRUNK | true | true
            highway=primary | PRIMARY | true | true
            highway=primary_link | PRIMARY | true | true
            highway=secondary | SECONDARY | true | true
            highway=secondary_link | SECONDARY | true | true
            highway=tertiary | TERTIARY | true | true
            highway=tertiary_link | TERTIARY | true | true
            highway=unclassified | UNCLASSIFIED | true | true
            highway=residential | RESIDENTIAL | true | true
            highway=living_street | LIVING_STREET | true | true
            highway=service | SERVICE | true | true
            highway=pedestrian | PEDESTRIAN | true | false
            highway=footway | FOOTWAY | true | false
            highway=footway;footway=crossing | CROSSING | true | false
            highway=footway;crossing=marked | CROSSING | true | false
            highway=footway;bridge=yes | FOOTBRIDGE | true | false
            highway=footway;footway=crossing;bridge=yes | CROSSING | true | false
            highway=path | PATH | true | false
            highway=steps | STEPS | true | false
            highway=cycleway;foot=yes | PATH | true | false
            highway=cycleway;foot=designated | PATH | true | false
            """)
    void mapsTable(String spec, RoadType type, boolean walk, boolean ride) {
        RoadFlags f = flags(spec);
        assertEquals(type, f.type());
        assertEquals(walk, f.walk());
        assertEquals(ride, f.ride());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            highway=cycleway
            highway=bus_stop
            highway=corridor
            """)
    void unsupportedIsEmpty(String spec) {
        assertTrue(OsmTagMapper.map(tags(spec)).isEmpty());
    }

    @Test
    void psvExceptionKeepsRide() {
        assertTrue(flags("highway=residential;motor_vehicle=no;psv=yes").ride());
        assertTrue(flags("highway=residential;access=no;bus=designated").ride());
        RoadFlags f = flags("highway=residential;motor_vehicle=no");
        assertTrue(f.walk());
        assertFalse(f.ride());
    }

    @Test
    void footYesBeatsAccessNo() {
        RoadFlags f = flags("highway=service;access=no;foot=yes");
        assertTrue(f.walk());
        assertFalse(f.ride());
    }

    @Test
    void footNoClearsWalk() {
        RoadFlags f = flags("highway=primary;foot=no");
        assertFalse(f.walk());
        assertTrue(f.ride());
    }

    @Test
    void bothFalseKeepsTypeDefault() {
        RoadFlags f = flags("highway=residential;access=no");
        assertTrue(f.walk());
        assertTrue(f.ride());
        RoadFlags g = flags("highway=footway;foot=no");
        assertTrue(g.walk());
        assertFalse(g.ride());
    }

    @Test
    void onewayVariants() {
        assertTrue(flags("highway=residential;oneway=-1").oneway());
        assertTrue(flags("highway=residential;oneway=yes").oneway());
        assertTrue(flags("highway=primary;junction=roundabout").oneway());
        assertFalse(flags("highway=residential;oneway=no").oneway());
    }

    @Test
    void namesFallBack() {
        RoadFlags f = flags("highway=residential;name:en=Corniche");
        assertEquals("Corniche", f.name());
        assertEquals("Corniche", f.nameEn());
        assertNull(f.nameAr());
        assertEquals("Main", flags("highway=residential;name=Main;name:en=Corniche").name());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            highway=platform | platform
            highway=construction | construction
            highway=proposed | proposed
            highway=raceway | raceway
            highway=elevator | elevator
            highway=service;service=parking_aisle | parking_aisle
            """)
    void skipReasons(String spec, String reason) {
        assertEquals(reason, OsmTagMapper.skipReason(tags(spec)));
    }

    @Test
    void noSkipReasonForNormalRoad() {
        assertNull(OsmTagMapper.skipReason(tags("highway=residential")));
    }
}

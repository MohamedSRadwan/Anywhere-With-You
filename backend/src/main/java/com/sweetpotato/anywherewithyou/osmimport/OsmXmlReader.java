package com.sweetpotato.anywherewithyou.osmimport;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

public final class OsmXmlReader {

    public record Data(List<OsmWay> ways, Map<Long, double[]> nodes, int waysRead, Map<String, Integer> skipped) {
    }

    private OsmXmlReader() {
    }

    public static Data read(InputStream in) {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);

        Map<Long, double[]> all = new HashMap<>();
        List<OsmWay> ways = new ArrayList<>();
        Map<String, Integer> skipped = new TreeMap<>();
        int waysRead = 0;
        long wayId = 0;
        List<Long> refs = null;
        Map<String, String> tags = null;

        try {
            XMLStreamReader r = factory.createXMLStreamReader(in);
            while (r.hasNext()) {
                int event = r.next();
                if (event == XMLStreamConstants.START_ELEMENT) {
                    switch (r.getLocalName()) {
                        case "node" -> {
                            String id = r.getAttributeValue(null, "id");
                            String lat = r.getAttributeValue(null, "lat");
                            String lon = r.getAttributeValue(null, "lon");
                            if (id != null && lat != null && lon != null) {
                                all.put(Long.parseLong(id), new double[]{Double.parseDouble(lat), Double.parseDouble(lon)});
                            }
                        }
                        case "way" -> {
                            wayId = Long.parseLong(r.getAttributeValue(null, "id"));
                            refs = new ArrayList<>();
                            tags = new HashMap<>();
                        }
                        case "nd" -> {
                            if (refs != null) {
                                refs.add(Long.parseLong(r.getAttributeValue(null, "ref")));
                            }
                        }
                        case "tag" -> {
                            if (tags != null) {
                                tags.put(r.getAttributeValue(null, "k"), r.getAttributeValue(null, "v"));
                            }
                        }
                        default -> {
                        }
                    }
                } else if (event == XMLStreamConstants.END_ELEMENT && "way".equals(r.getLocalName()) && refs != null) {
                    if (tags.containsKey("highway")) {
                        waysRead++;
                        if ("yes".equals(tags.get("area"))) {
                            skipped.merge("area", 1, Integer::sum);
                        } else {
                            long[] ids = refs.stream().filter(all::containsKey).mapToLong(Long::longValue).toArray();
                            if (ids.length < 2) {
                                skipped.merge("missing_nodes", 1, Integer::sum);
                            } else {
                                if ("-1".equals(tags.get("oneway"))) {
                                    reverse(ids);
                                }
                                ways.add(new OsmWay(wayId, ids, Map.copyOf(tags)));
                            }
                        }
                    }
                    refs = null;
                    tags = null;
                }
            }
        } catch (XMLStreamException | NumberFormatException e) {
            throw new IllegalArgumentException("Invalid OSM XML: " + e.getMessage(), e);
        }

        Map<Long, double[]> used = new HashMap<>();
        for (OsmWay way : ways) {
            for (long id : way.nodeIds()) {
                used.put(id, all.get(id));
            }
        }
        return new Data(ways, used, waysRead, skipped);
    }

    private static void reverse(long[] a) {
        for (int i = 0, j = a.length - 1; i < j; i++, j--) {
            long tmp = a[i];
            a[i] = a[j];
            a[j] = tmp;
        }
    }
}

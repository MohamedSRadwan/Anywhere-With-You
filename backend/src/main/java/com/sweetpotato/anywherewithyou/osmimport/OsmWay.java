package com.sweetpotato.anywherewithyou.osmimport;

import java.util.Map;

public record OsmWay(long id, long[] nodeIds, Map<String, String> tags) {
}

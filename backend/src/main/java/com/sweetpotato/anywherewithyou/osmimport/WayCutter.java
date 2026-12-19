package com.sweetpotato.anywherewithyou.osmimport;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class WayCutter {

    public record Piece(long fromNode, long toNode, int pieceIdx, long[] nodeIds) {
    }

    private record Pair(long from, long to) {
    }

    private final Map<Long, Integer> usage = new HashMap<>();

    public WayCutter(Collection<OsmWay> ways) {
        for (OsmWay way : ways) {
            for (long node : way.nodeIds()) {
                usage.merge(node, 1, Integer::sum);
            }
        }
    }

    public List<Piece> cut(OsmWay way) {
        long[] n = way.nodeIds();
        List<Piece> pieces = new ArrayList<>();
        Map<Pair, Integer> seen = new HashMap<>();
        int start = 0;
        for (int i = 1; i < n.length; i++) {
            if (i == n.length - 1 || usage.getOrDefault(n[i], 0) >= 2) {
                int idx = seen.merge(new Pair(n[start], n[i]), 1, Integer::sum) - 1;
                pieces.add(new Piece(n[start], n[i], idx, Arrays.copyOfRange(n, start, i + 1)));
                start = i;
            }
        }
        return pieces;
    }
}

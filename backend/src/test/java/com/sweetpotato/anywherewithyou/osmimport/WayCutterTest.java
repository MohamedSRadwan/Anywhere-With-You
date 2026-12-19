package com.sweetpotato.anywherewithyou.osmimport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;

class WayCutterTest {

    static OsmWay way(long id, long... nodes) {
        return new OsmWay(id, nodes, Map.of());
    }

    static List<List<Long>> nodes(List<WayCutter.Piece> pieces) {
        return pieces.stream().map(p -> LongStream.of(p.nodeIds()).boxed().toList()).toList();
    }

    @Test
    void interiorCrossingCutsIntoTwoPieces() {
        OsmWay a = way(1, 1, 2, 3, 4, 5);
        OsmWay b = way(2, 6, 3, 7);
        var cutter = new WayCutter(List.of(a, b));
        assertEquals(List.of(List.of(1L, 2L, 3L), List.of(3L, 4L, 5L)), nodes(cutter.cut(a)));
    }

    @Test
    void noSharedNodesGivesOnePiece() {
        OsmWay a = way(1, 1, 2, 3);
        OsmWay b = way(2, 4, 5, 6);
        var pieces = new WayCutter(List.of(a, b)).cut(a);
        assertEquals(1, pieces.size());
        assertEquals(1L, pieces.get(0).fromNode());
        assertEquals(3L, pieces.get(0).toNode());
        assertEquals(0, pieces.get(0).pieceIdx());
    }

    @Test
    void closedLoopTouchingItself() {
        OsmWay a = way(1, 1, 2, 3, 4, 2);
        var pieces = new WayCutter(List.of(a)).cut(a);
        assertEquals(List.of(List.of(1L, 2L), List.of(2L, 3L, 4L, 2L)), nodes(pieces));
    }

    @Test
    void simpleClosedRingIsOnePiece() {
        OsmWay a = way(1, 1, 2, 3, 1);
        var pieces = new WayCutter(List.of(a)).cut(a);
        assertEquals(1, pieces.size());
        assertEquals(1L, pieces.get(0).fromNode());
        assertEquals(1L, pieces.get(0).toNode());
    }

    @Test
    void endpointOnlyJunctionDoesNotSplit() {
        OsmWay a = way(1, 1, 2, 3);
        OsmWay b = way(2, 3, 4, 5);
        var cutter = new WayCutter(List.of(a, b));
        assertEquals(1, cutter.cut(a).size());
        assertEquals(1, cutter.cut(b).size());
    }

    @Test
    void repeatedPairsGetIncreasingPieceIdx() {
        OsmWay a = way(1, 1, 2, 3, 2, 3, 4);
        var pieces = new WayCutter(List.of(a)).cut(a);
        assertEquals(List.of(List.of(1L, 2L), List.of(2L, 3L), List.of(3L, 2L), List.of(2L, 3L), List.of(3L, 4L)),
                nodes(pieces));
        assertEquals(0, pieces.get(1).pieceIdx());
        assertEquals(1, pieces.get(3).pieceIdx());
    }
}

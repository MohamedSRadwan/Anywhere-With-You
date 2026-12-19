package com.sweetpotato.anywherewithyou.osmimport;

import com.sweetpotato.anywherewithyou.osmimport.ImportPlan.NodeRecord;
import com.sweetpotato.anywherewithyou.osmimport.ImportPlan.RoadRecord;
import com.sweetpotato.anywherewithyou.osmimport.ImportPlan.SegmentRecord;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class WalkComponentReporter {

    public record Component(int segmentCount, List<Long> wayIds, double lat, double lon) {
    }

    private WalkComponentReporter() {
    }

    public static List<Component> report(ImportPlan plan, int minComponent) {
        Set<Long> walkRoads = new HashSet<>();
        for (RoadRecord road : plan.roads()) {
            if (road.walk()) {
                walkRoads.add(road.osmId());
            }
        }
        List<SegmentRecord> walkable = plan.segments().stream().filter(s -> walkRoads.contains(s.roadOsmId())).toList();

        Map<Long, Long> parent = new HashMap<>();
        for (SegmentRecord s : walkable) {
            long a = find(parent, s.fromOsmNode());
            long b = find(parent, s.toOsmNode());
            if (a != b) {
                parent.put(a, b);
            }
        }

        Map<Long, List<SegmentRecord>> groups = new HashMap<>();
        for (SegmentRecord s : walkable) {
            groups.computeIfAbsent(find(parent, s.fromOsmNode()), key -> new ArrayList<>()).add(s);
        }

        Map<Long, NodeRecord> nodes = plan.nodes().stream().collect(Collectors.toMap(NodeRecord::osmNodeId, n -> n));
        List<Component> small = new ArrayList<>();
        for (List<SegmentRecord> group : groups.values()) {
            if (group.size() < minComponent) {
                NodeRecord node = nodes.get(group.get(0).fromOsmNode());
                List<Long> wayIds = group.stream().map(SegmentRecord::roadOsmId).distinct().sorted().toList();
                small.add(new Component(group.size(), wayIds, node.lat(), node.lon()));
            }
        }
        small.sort(Comparator.comparingInt(Component::segmentCount).thenComparing(c -> c.wayIds().get(0)));
        return small;
    }

    private static long find(Map<Long, Long> parent, long x) {
        long root = x;
        while (parent.getOrDefault(root, root) != root) {
            root = parent.get(root);
        }
        while (x != root) {
            long next = parent.get(x);
            parent.put(x, root);
            x = next;
        }
        return root;
    }
}

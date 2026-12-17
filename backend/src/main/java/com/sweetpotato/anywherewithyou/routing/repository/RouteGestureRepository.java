package com.sweetpotato.anywherewithyou.routing.repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Reads which gesture picture, if any, each route revision has. */
@Repository
public class RouteGestureRepository {

    private final JdbcTemplate jdbc;

    public RouteGestureRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Map<Long, Long> findGestureAssetIds(Collection<Long> revisionIds) {
        if (revisionIds.isEmpty()) {
            return Map.of();
        }

        String placeholders = revisionIds.stream().map(id -> "?").collect(Collectors.joining(", "));
        Map<Long, Long> gestures = new HashMap<>();
        jdbc.query(
                "SELECT id, gesture_asset_id FROM route_revisions"
                        + " WHERE gesture_asset_id IS NOT NULL AND id IN (" + placeholders + ")",
                rs -> {
                    gestures.put(rs.getLong("id"), rs.getLong("gesture_asset_id"));
                },
                revisionIds.toArray());
        return gestures;
    }
}

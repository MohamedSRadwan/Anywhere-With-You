package com.sweetpotato.anywherewithyou.routing.osm;

import static com.sweetpotato.anywherewithyou.routing.osm.RealLines.OSM_MARKER;

import com.sweetpotato.anywherewithyou.routing.osm.RealLines.Line;
import com.sweetpotato.anywherewithyou.routing.osm.WaypointRouter.Match;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Stores a matched line as an approved route: {@code routes} row, one {@code route_revisions} row,
 * its {@code route_revision_segments}, then the revision's {@code path} built from those segments
 * (each reversed when driven backwards) so path and segments always agree.
 */
@Component
public class RealRouteWriter {

	private static final String CAVEAT = " Runs on real OpenStreetMap roads. Duration is an estimate. " + OSM_MARKER;
	private static final String CAVEAT_AR = " يسير على طرق OpenStreetMap الفعلية. المدة تقديرية.";

	private final JdbcTemplate jdbc;

	public RealRouteWriter(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public UUID contributorId(String email) {
		List<UUID> ids = jdbc.queryForList("SELECT id FROM users WHERE lower(email) = lower(?)", UUID.class, email);
		if (ids.isEmpty()) {
			throw new IllegalStateException("No user with email " + email + "; set osm.import.contributor-email");
		}
		return ids.getFirst();
	}

	public boolean exists(String titleEn) {
		Integer n = jdbc.queryForObject(
				"SELECT count(*) FROM route_revisions WHERE title_en = ? AND description_en LIKE ?", Integer.class,
				titleEn, "%" + OSM_MARKER);
		return n != null && n > 0;
	}

	@Transactional
	public long write(UUID contributor, Line line, Match match) {
		List<Long> vehicle = jdbc.queryForList("SELECT id FROM vehicle_types WHERE code = ?", Long.class,
				line.vehicleCode());
		if (vehicle.isEmpty()) {
			throw new IllegalStateException("Unknown vehicle type " + line.vehicleCode());
		}
		String from = line.waypoints().getFirst().label();
		String to = line.waypoints().getLast().label();

		Long routeId = jdbc.queryForObject("INSERT INTO routes (contributor_id) VALUES (?) RETURNING id", Long.class,
				contributor);
		Long revisionId = jdbc.queryForObject("""
				INSERT INTO route_revisions (route_id, revision, author_id, title_en, title_ar, description_en,
				    description_ar, vehicle_type_id, fare, duration_min, status, reviewer_id, submitted_at, reviewed_at)
				VALUES (?, 1, ?, ?, ?, ?, ?, ?, ?, ?, 'APPROVED', ?, now(), now())
				RETURNING id
				""", Long.class, routeId, contributor, line.titleEn(),
				from + " - " + to + " (" + line.viaAr() + ")", line.source() + CAVEAT,
				"المصدر: بيانات منشورة." + CAVEAT_AR, vehicle.getFirst(), line.fare(), line.durationMin(),
				contributor);

		int[] seq = {0};
		jdbc.batchUpdate("""
				INSERT INTO route_revision_segments (revision_id, seq, segment_id, reversed)
				VALUES (?, ?, ?, ?)
				""", match.segments(), 500, (ps, use) -> {
			ps.setLong(1, revisionId);
			ps.setInt(2, seq[0]++);
			ps.setLong(3, use.segmentId());
			ps.setBoolean(4, use.reversed());
		});

		jdbc.update("""
				UPDATE route_revisions SET
				    path = (SELECT ST_RemoveRepeatedPoints(ST_MakeLine(array_agg(
				                CASE WHEN rs.reversed THEN ST_Reverse(s.geom) ELSE s.geom END ORDER BY rs.seq)))
				            FROM route_revision_segments rs JOIN road_segments s ON s.id = rs.segment_id
				            WHERE rs.revision_id = ?),
				    segments_matched_at = now()
				WHERE id = ?
				""", revisionId, revisionId);
		jdbc.update("UPDATE routes SET current_revision_id = ? WHERE id = ?", revisionId, routeId);
		return routeId;
	}
}

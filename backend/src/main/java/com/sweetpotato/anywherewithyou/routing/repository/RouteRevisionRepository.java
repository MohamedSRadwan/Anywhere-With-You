package com.sweetpotato.anywherewithyou.routing.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;

public interface RouteRevisionRepository extends JpaRepository<RouteRevision, Long> {

	/**
	 * Live revisions that pass within radius metres of both ends, in travel order.
	 * Fractions are computed in lon/lat space, so they are slightly approximate.
	 * rideGeometry is cut from the path with those same fractions, so it starts and
	 * ends exactly at the board and alight points.
	 * Later migration: GiST index on CAST(path AS geography).
	 */
	@Query(
			value = """
					WITH q AS (
					    SELECT ST_SetSRID(ST_MakePoint(:originLon, :originLat), 4326) AS origin,
					           ST_SetSRID(ST_MakePoint(:destLon, :destLat), 4326) AS destination
					),
					c AS (
					    SELECT rv.id, rv.fare, rv.duration_min, rv.path,
					           rv.title_en, rv.title_ar,
					           vt.code AS vehicle_code,
					           vt.name_en AS vehicle_name_en,
					           vt.name_ar AS vehicle_name_ar,
					           vt.color AS vehicle_color,
					           q.origin, q.destination,
					           ST_LineLocatePoint(rv.path, q.origin) AS board_f,
					           ST_LineLocatePoint(rv.path, q.destination) AS alight_f
					    FROM routes r
					    JOIN route_revisions rv ON rv.id = r.current_revision_id
					    JOIN vehicle_types vt ON vt.id = rv.vehicle_type_id
					    CROSS JOIN q
					    WHERE r.archived_at IS NULL
					      AND ST_DWithin(CAST(rv.path AS geography),
					                     CAST(q.origin AS geography), :radius)
					      AND ST_DWithin(CAST(rv.path AS geography),
					                     CAST(q.destination AS geography), :radius)
					),
					p AS (
					    SELECT c.*,
					           ST_LineInterpolatePoint(c.path, c.board_f) AS board,
					           ST_LineInterpolatePoint(c.path, c.alight_f) AS alight
					    FROM c
					    WHERE c.board_f < c.alight_f
					)
					SELECT p.id AS "revisionId",
					       p.title_en AS "titleEn",
					       p.title_ar AS "titleAr",
					       p.vehicle_code AS "vehicleCode",
					       p.vehicle_name_en AS "vehicleNameEn",
					       p.vehicle_name_ar AS "vehicleNameAr",
					       p.vehicle_color AS "vehicleColor",
					       p.fare AS "fare",
					       p.duration_min AS "durationMin",
					       p.board_f AS "boardFraction",
					       p.alight_f AS "alightFraction",
					       ST_X(p.board) AS "boardLon",
					       ST_Y(p.board) AS "boardLat",
					       ST_X(p.alight) AS "alightLon",
					       ST_Y(p.alight) AS "alightLat",
					       ST_Distance(CAST(p.origin AS geography),
					                   CAST(p.board AS geography)) AS "walkToBoardMeters",
					       ST_Distance(CAST(p.alight AS geography),
					                   CAST(p.destination AS geography)) AS "walkFromAlightMeters",
					       ST_AsGeoJSON(ST_LineSubstring(p.path, p.board_f, p.alight_f), 6)
					           AS "rideGeometry"
					FROM p
					""",
			nativeQuery = true)
	List<DirectJourneyCandidate> findDirectCandidates(
			@Param("originLon") double originLon, @Param("originLat") double originLat,
			@Param("destLon") double destLon, @Param("destLat") double destLat,
			@Param("radius") double radiusMeters);

	// Fetches a page of the signed-in contributor's revisions that match the
	// visible statuses (excluding drafts/withdrawn), newest first so recent
	// submissions appear at the top of each status section.
	Page<RouteRevision> findByAuthorIdAndStatusInOrderByCreatedAtDesc(
			UUID authorId, Collection<RevisionStatus> statuses, Pageable pageable);

	// Review queue: revisions in a given moderation state, newest first.
	Page<RouteRevision> findByStatusOrderByCreatedAtDesc(
			RevisionStatus status, Pageable pageable);

	List<RouteRevision> findByTitleEnAndDescriptionEnContaining(String titleEn, String descriptionMarker);

	boolean existsByRouteArchivedAtIsNullAndVehicleTypeAndStatusInAndTitleEnIgnoreCase(
			VehicleType vehicleType, Collection<RevisionStatus> statuses, String titleEn);

	boolean existsByRouteArchivedAtIsNullAndVehicleTypeAndStatusInAndTitleAr(
			VehicleType vehicleType, Collection<RevisionStatus> statuses, String titleAr);
}
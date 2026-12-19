package com.sweetpotato.anywherewithyou.routing.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.sweetpotato.anywherewithyou.routing.model.Route;

public interface RouteRepository extends JpaRepository<Route, Long> {
	@Query(value = """
			SELECT CAST(json_build_object(
			    'type', 'FeatureCollection',
			    'features', COALESCE(json_agg(json_build_object(
			        'type', 'Feature',
			        'id', r.id,
			        'properties', json_build_object(
			            'nameEn', rr.title_en,
			            'nameAr', rr.title_ar
			        ),
			        'geometry', CAST(ST_AsGeoJSON(
			            ST_Simplify(rr.path, :tolerance, true), 6
			        ) AS json)
			    )), CAST('[]' AS json))
			) AS text)
			FROM routes r
			JOIN route_revisions rr
			  ON rr.id = r.current_revision_id AND rr.route_id = r.id
			WHERE r.archived_at IS NULL
			  AND rr.status = 'APPROVED'
			  AND ST_NPoints(rr.path) >= 2
			  AND rr.path && ST_Transform(ST_TileEnvelope(:z, :x, :y), 4326)
			""", nativeQuery = true)
	String findApprovedRouteTile(@Param("z") int z, @Param("x") int x,
			@Param("y") int y, @Param("tolerance") double tolerance);

	@Query(value = """
			SELECT CAST(json_build_object(
			    'type', 'FeatureCollection',
			    'features', COALESCE(json_agg(json_build_object(
			        'type', 'Feature',
			        'id', r.id,
			        'properties', json_build_object(
			            'nameEn', rr.title_en,
			            'nameAr', rr.title_ar
			        ),
			        'geometry', CAST(ST_AsGeoJSON(rr.path, 6) AS json)
			    )), CAST('[]' AS json))
			) AS text)
			FROM routes r
			JOIN route_revisions rr
			  ON rr.id = r.current_revision_id AND rr.route_id = r.id
			WHERE r.archived_at IS NULL
			  AND rr.status = 'APPROVED'
			  AND ST_NPoints(rr.path) >= 2
			""", nativeQuery = true)
	String findAllApprovedRoutes();
}

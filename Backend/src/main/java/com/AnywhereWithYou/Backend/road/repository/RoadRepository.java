package com.AnywhereWithYou.Backend.road.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import com.AnywhereWithYou.Backend.road.model.Road;

public interface RoadRepository extends JpaRepository<Road, Long> {
	@Query(
			value = """
					SELECT CAST(json_build_object(
					    'type', 'FeatureCollection',
					    'features', COALESCE(json_agg(json_build_object(
					        'type', 'Feature',
					        'id', r.id,
					        'properties', json_build_object(
					            'name', r.name
					        ),
					        'geometry', CAST(ST_AsGeoJSON(ST_Simplify(r.geom, :tolerance, true), 6) AS json)
					    )), CAST('[]' AS json))
					) AS text)
					FROM roads r
					WHERE r.geom && ST_Transform(ST_TileEnvelope(:z, :x, :y), 4326)
					""",
			nativeQuery = true)
	String findTileFeatureCollection(@Param("z") int z, @Param("x") int x,
			@Param("y") int y, @Param("tolerance") double tolerance);
}

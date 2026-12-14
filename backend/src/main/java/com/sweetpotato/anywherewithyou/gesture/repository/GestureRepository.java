package com.sweetpotato.anywherewithyou.gesture.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.gesture.model.Gesture;

public interface GestureRepository extends JpaRepository<Gesture, Long> {
	Optional<Gesture> findByIdAndRemovedAtIsNull(Long id);

	Optional<Gesture> findByIdAndRemovedAtIsNullAndAsset_Uploader_Id(Long id,
			UUID uploaderId);

	@Query("""
			select count(g) from Gesture g
			where g.asset.uploader.id = :uploaderId
			  and g.removedAt is null
			  and not exists (select 1 from RouteRevision r where r.gesture = g)
			""")
	long countUnattachedByUploader(@Param("uploaderId") UUID uploaderId);

	@Query("""
			select g from Gesture g join fetch g.asset
			where g.removedAt is null
			  and g.createdAt < :cutoff
			  and g.id > :afterId
			  and not exists (select 1 from RouteRevision r where r.gesture = g)
			order by g.id
			""")
	List<Gesture> findUnattachedCreatedBefore(@Param("cutoff") Instant cutoff,
			@Param("afterId") Long afterId, Pageable pageable);

	@Modifying
	@Transactional
	@Query("""
			delete from Gesture g
			where g.id = :id
				and g.removedAt is null
				and not exists (
						select r.id from RouteRevision r
						where r.gesture = g
				)
			""")
	int deleteIfUnattached(@Param("id") Long id);
}

package com.sweetpotato.anywherewithyou.asset.repository;

import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.asset.model.AssetStatus;

public interface AssetRepository extends JpaRepository<Asset, Long> {
	List<Asset> findByStatusAndUpdatedAtBeforeAndIdGreaterThanOrderByIdAsc(
			AssetStatus status, Instant cutoff, Long afterId, Pageable pageable);

	@Transactional
	@Modifying
	@Query("""
			update Asset a
			set a.status = com.sweetpotato.anywherewithyou.asset.model.AssetStatus.READY
			where a.id = :id
			  and a.status = com.sweetpotato.anywherewithyou.asset.model.AssetStatus.PENDING
			""")
	int markReady(@Param("id") Long id);

	@Transactional
	@Modifying
	@Query("""
			update Asset a
			set a.status = com.sweetpotato.anywherewithyou.asset.model.AssetStatus.PUBLISHING
			where a.id = :id
			  and a.status = com.sweetpotato.anywherewithyou.asset.model.AssetStatus.READY
			  and a.access = com.sweetpotato.anywherewithyou.asset.model.AssetAccess.PRIVATE
			""")
	int markPublishing(@Param("id") Long id);

	@Transactional
	@Modifying
	@Query("""
			update Asset a
			set a.status = com.sweetpotato.anywherewithyou.asset.model.AssetStatus.READY,
				a.access = com.sweetpotato.anywherewithyou.asset.model.AssetAccess.PUBLIC
			where a.id = :id
			  and a.status = com.sweetpotato.anywherewithyou.asset.model.AssetStatus.PUBLISHING
			""")
	int markPublic(@Param("id") Long id);

	@Transactional
	@Modifying
	@Query("""
			update Asset a
			set a.status = com.sweetpotato.anywherewithyou.asset.model.AssetStatus.DELETING
			where a.id = :id
			  and a.status in (com.sweetpotato.anywherewithyou.asset.model.AssetStatus.READY,
							   com.sweetpotato.anywherewithyou.asset.model.AssetStatus.PUBLISHING)
			""")
	int markDeleting(@Param("id") Long id);

	@Transactional
	@Modifying
	@Query("""
			update Asset a
			set a.status = com.sweetpotato.anywherewithyou.asset.model.AssetStatus.DELETED
			where a.id = :id
			""")
	int markDeleted(@Param("id") Long id);
}

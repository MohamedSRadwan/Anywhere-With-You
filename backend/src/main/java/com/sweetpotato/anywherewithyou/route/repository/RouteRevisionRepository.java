package com.sweetpotato.anywherewithyou.route.repository;

import java.util.Collection;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sweetpotato.anywherewithyou.route.model.RouteRevision;
import com.sweetpotato.anywherewithyou.route.model.RouteRevisionStatus;

public interface RouteRevisionRepository extends JpaRepository<RouteRevision, Long> {
	// Fetches a page of the signed-in contributor's revisions that match the
	// visible statuses (excluding drafts/withdrawn), newest first so recent
	// submissions appear at the top of each status section.
	Page<RouteRevision> findByAuthorIdAndStatusInOrderByCreatedAtDesc(
			UUID authorId, Collection<RouteRevisionStatus> statuses, Pageable pageable);
}

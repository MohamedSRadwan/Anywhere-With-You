package com.sweetpotato.anywherewithyou.route.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sweetpotato.anywherewithyou.route.model.RouteRevision;
import com.sweetpotato.anywherewithyou.route.model.RouteRevisionStatus;

public interface RouteRevisionRepository extends JpaRepository<RouteRevision, Long> {
	// Fetches only the signed-in contributor's revisions that match the visible
	// statuses (excluding drafts/withdrawn), newest first so recent submissions
	// appear at the top of each status section.
	List<RouteRevision> findByAuthorIdAndStatusInOrderByCreatedAtDesc(
			UUID authorId, Collection<RouteRevisionStatus> statuses);
}

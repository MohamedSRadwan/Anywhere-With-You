package com.sweetpotato.anywherewithyou.route.service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sweetpotato.anywherewithyou.contribution.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.route.dto.RouteSubmissionRequest;
import com.sweetpotato.anywherewithyou.route.exception.DuplicateRouteException;
import com.sweetpotato.anywherewithyou.route.exception.InvalidRouteSubmissionException;
import com.sweetpotato.anywherewithyou.contribution.mapper.ContributionMapper;
import com.sweetpotato.anywherewithyou.gesture.service.GestureService;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.routing.model.Route;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;

@Service
public class RouteSubmissionService {
	private static final GeometryFactory GEOMETRY =
			new GeometryFactory(new PrecisionModel(), 4326);
	private static final List<RevisionStatus> ACTIVE_STATUSES =
			List.of(RevisionStatus.APPROVED, RevisionStatus.UNDER_REVIEW);

	private final RouteRepository routeRepository;
	private final RouteRevisionRepository revisionRepository;
	private final ContributionMapper contributionMapper;
	private final GestureService gestureService;

	public RouteSubmissionService(
			RouteRepository routeRepository,
			RouteRevisionRepository revisionRepository,
			ContributionMapper contributionMapper,
			GestureService gestureService) {
		this.routeRepository = routeRepository;
		this.revisionRepository = revisionRepository;
		this.contributionMapper = contributionMapper;
		this.gestureService = gestureService;
	}

	@Transactional
	public ContributionDTO submit(UUID contributorId, RouteSubmissionRequest request) {
		String titleEn = trimToNull(request.titleEn());
		String titleAr = trimToNull(request.titleAr());
		if (titleEn == null && titleAr == null) {
			throw new InvalidRouteSubmissionException(
					"An English or Arabic route title is required.");
		}

		VehicleType vehicleType = request.vehicleType();

		if (routeAlreadyExists(vehicleType, titleEn, titleAr)) {
			throw new DuplicateRouteException("A route with this title already exists.");
		}
		var gesture = request.gestureId() == null ? null
				: gestureService.requireOwnedGesture(request.gestureId(), contributorId);

		Route route = routeRepository.saveAndFlush(
				Route.builder().contributorId(contributorId).build());
		LineString path = GEOMETRY.createLineString(request.path().stream()
				.map(point -> new Coordinate(point.lng(), point.lat()))
				.toArray(Coordinate[]::new));
		RouteRevision revision = revisionRepository.saveAndFlush(RouteRevision.builder()
				.route(route)
				.revision(1)
				.authorId(contributorId)
				.titleEn(titleEn)
				.titleAr(titleAr)
				.descriptionEn(request.descriptionEn())
				.descriptionAr(request.descriptionAr())
				.vehicleType(vehicleType)
				.gesture(gesture)
				.fare(request.fare())
				.durationMin(request.durationMin())
				.path(path)
				.status(RevisionStatus.UNDER_REVIEW)
				.submittedAt(Instant.now())
				.build());

		return contributionMapper.toRequest(revision);
	}

	private boolean routeAlreadyExists(VehicleType vehicleType, String titleEn, String titleAr) {
		boolean existsEn = titleEn != null && revisionRepository
				.existsByRouteArchivedAtIsNullAndVehicleTypeAndStatusInAndTitleEnIgnoreCase(
						vehicleType, ACTIVE_STATUSES, titleEn);
		boolean existsAr = titleAr != null && revisionRepository
				.existsByRouteArchivedAtIsNullAndVehicleTypeAndStatusInAndTitleAr(
						vehicleType, ACTIVE_STATUSES, titleAr);
		return existsEn || existsAr;
	}

	private static String trimToNull(String value) {
		if (value == null) {
			return null;
		}
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}
}

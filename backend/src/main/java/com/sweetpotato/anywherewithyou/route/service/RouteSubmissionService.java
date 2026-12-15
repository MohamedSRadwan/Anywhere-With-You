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

import com.sweetpotato.anywherewithyou.contribution.dto.ContributionRequestDTO;
import com.sweetpotato.anywherewithyou.route.dto.RouteSubmissionRequest;
import com.sweetpotato.anywherewithyou.route.exception.DuplicateRouteException;
import com.sweetpotato.anywherewithyou.route.exception.InvalidRouteSubmissionException;
import com.sweetpotato.anywherewithyou.contribution.mapper.ContributionMapper;
import com.sweetpotato.anywherewithyou.routing.model.RevisionStatus;
import com.sweetpotato.anywherewithyou.routing.model.Route;
import com.sweetpotato.anywherewithyou.routing.model.RouteRevision;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRepository;
import com.sweetpotato.anywherewithyou.routing.repository.RouteRevisionRepository;
import com.sweetpotato.anywherewithyou.routing.repository.VehicleTypeRepository;
import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;

@Service
public class RouteSubmissionService {
	private static final GeometryFactory GEOMETRY =
			new GeometryFactory(new PrecisionModel(), 4326);
	private static final List<RevisionStatus> ACTIVE_STATUSES =
			List.of(RevisionStatus.APPROVED, RevisionStatus.UNDER_REVIEW);

	private final RouteRepository routeRepository;
	private final RouteRevisionRepository revisionRepository;
	private final VehicleTypeRepository vehicleTypeRepository;
	private final ContributionMapper contributionMapper;

	public RouteSubmissionService(
			RouteRepository routeRepository,
			RouteRevisionRepository revisionRepository,
			VehicleTypeRepository vehicleTypeRepository,
			ContributionMapper contributionMapper) {
		this.routeRepository = routeRepository;
		this.revisionRepository = revisionRepository;
		this.vehicleTypeRepository = vehicleTypeRepository;
		this.contributionMapper = contributionMapper;
	}

	@Transactional
	public ContributionRequestDTO submit(UUID contributorId, RouteSubmissionRequest request) {
		String titleEn = trimToNull(request.titleEn());
		String titleAr = trimToNull(request.titleAr());
		if (titleEn == null && titleAr == null) {
			throw new InvalidRouteSubmissionException(
					"An English or Arabic route title is required.");
		}

		VehicleType vehicleType = vehicleTypeRepository.findByCode(request.vehicleCode())
				.orElseThrow(() -> new ResourceNotFoundException("Vehicle type not found."));

		if (routeAlreadyExists(vehicleType, titleEn, titleAr)) {
			throw new DuplicateRouteException("A route with this title already exists.");
		}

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

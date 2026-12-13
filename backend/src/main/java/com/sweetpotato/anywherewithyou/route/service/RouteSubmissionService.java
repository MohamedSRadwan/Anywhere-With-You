package com.sweetpotato.anywherewithyou.route.service;

import java.time.Instant;
import java.util.UUID;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.sweetpotato.anywherewithyou.route.dto.ContributionDTO;
import com.sweetpotato.anywherewithyou.route.dto.RouteSubmissionRequest;
import com.sweetpotato.anywherewithyou.route.mapper.ContributionMapper;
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
	public ContributionDTO submit(UUID contributorId, RouteSubmissionRequest request) {
		if (isBlank(request.titleEn()) && isBlank(request.titleAr())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"An English or Arabic route title is required.");
		}

		VehicleType vehicleType = vehicleTypeRepository.findByCode(request.vehicleCode())
				.orElseThrow(() -> new ResourceNotFoundException("Vehicle type not found."));

		Route route = routeRepository.saveAndFlush(
				Route.builder().contributorId(contributorId).build());
		LineString path = GEOMETRY.createLineString(request.path().stream()
				.map(point -> new Coordinate(point.lng().doubleValue(), point.lat().doubleValue()))
				.toArray(Coordinate[]::new));
		RouteRevision revision = revisionRepository.saveAndFlush(RouteRevision.builder()
				.route(route)
				.revision(1)
				.authorId(contributorId)
				.titleEn(request.titleEn())
				.titleAr(request.titleAr())
				.descriptionEn(request.descriptionEn())
				.descriptionAr(request.descriptionAr())
				.vehicleType(vehicleType)
				.fare(request.fare())
				.durationMin(request.durationMin())
				.path(path)
				.status(RevisionStatus.UNDER_REVIEW)
				.submittedAt(Instant.now())
				.build());

		return contributionMapper.toResponse(revision);
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}

package com.sweetpotato.anywherewithyou.route.controller;

import java.util.ArrayList;
import java.util.List;

import org.locationtech.jts.geom.Coordinate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sweetpotato.anywherewithyou.route.dto.SnapRequestDto;
import com.sweetpotato.anywherewithyou.route.dto.SnapResponseDto;
import com.sweetpotato.anywherewithyou.route.dto.SnapResult;
import com.sweetpotato.anywherewithyou.route.service.RoadSnappingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/snap")
public class RoadSnapController {

    private final RoadSnappingService roadSnappingService;

    public RoadSnapController(RoadSnappingService roadSnappingService) {
        this.roadSnappingService = roadSnappingService;
    }

    @PostMapping
    public ResponseEntity<SnapResponseDto> snap(@RequestBody @Valid SnapRequestDto request) {
        if (request.points().size() < 2) {
            return ResponseEntity.ok(
                    SnapResponseDto.fromPoints(request.points()));
        }

        SnapResult snapResult = roadSnappingService.snapToRoads(request.points());

        // Convert JTS LineString back to [[lng,lat],...] for Flutter
        List<double[]> coordinates = new ArrayList<>();
        for (Coordinate c : snapResult.path().getCoordinates()) {
            coordinates.add(new double[] { c.x, c.y });
        }

        return ResponseEntity
                .ok(new SnapResponseDto(coordinates, snapResult.pathDistance(),
                        snapResult.durationMinutes(), snapResult.isFallback()));
    }

}

package com.sweetpotato.anywherewithyou.route.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sweetpotato.anywherewithyou.route.dto.SnapRequestDto;
import com.sweetpotato.anywherewithyou.route.dto.SnapResponseDto;
import com.sweetpotato.anywherewithyou.route.dto.SnapResult;
import com.sweetpotato.anywherewithyou.route.service.RoadSnappingService;
import com.sweetpotato.anywherewithyou.routing.model.GeoPoint;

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
        SnapResult snapResult = roadSnappingService.snapToRoads(request.points());

        List<GeoPoint> coordinates = Arrays.stream(snapResult.path().getCoordinates())
                .map(c -> new GeoPoint(c.y, c.x))
                .toList();

        return ResponseEntity
                .ok(new SnapResponseDto(coordinates, snapResult.pathDistance(),
                        snapResult.durationMinutes(), snapResult.isFallback()));
    }

}

package com.sweetpotato.anywherewithyou.district.controller;

import com.sweetpotato.anywherewithyou.district.dto.DistrictDTO;
import com.sweetpotato.anywherewithyou.district.service.DistrictService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes {@code GET /districts} (SCRUM-84) so signed-in riders can pick
 * an origin or destination by district name.
 */
@RestController
@RequestMapping("/districts")
@RequiredArgsConstructor
public class DistrictController {
    private final DistrictService districtService;

    @GetMapping
    public ResponseEntity<List<DistrictDTO>> getDistricts() {
        return ResponseEntity.ok(districtService.getAllDistricts());
    }
}

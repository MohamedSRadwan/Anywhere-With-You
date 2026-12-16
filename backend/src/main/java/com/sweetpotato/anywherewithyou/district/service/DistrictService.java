package com.sweetpotato.anywherewithyou.district.service;

import com.sweetpotato.anywherewithyou.district.dto.DistrictDTO;
import com.sweetpotato.anywherewithyou.district.model.District;
import com.sweetpotato.anywherewithyou.district.repository.DistrictRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-only service exposing seeded districts to the journey planner.
 */
@Service
@RequiredArgsConstructor
public class DistrictService {
    private final DistrictRepository districtRepository;

    @Transactional(readOnly = true)
    public List<DistrictDTO> getAllDistricts() {
        return districtRepository.findAllByOrderByNameEnAsc().stream()
                .map(this::toDTO)
                .toList();
    }

    private DistrictDTO toDTO(District district) {
        return new DistrictDTO(
                district.getId(),
                district.getCode(),
                district.getNameEn(),
                district.getNameAr(),
                district.getLatitude(),
                district.getLongitude()
        );
    }
}

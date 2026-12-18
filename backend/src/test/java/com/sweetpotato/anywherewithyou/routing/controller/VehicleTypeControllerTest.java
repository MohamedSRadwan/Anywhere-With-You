package com.sweetpotato.anywherewithyou.routing.controller;

import com.sweetpotato.anywherewithyou.routing.model.VehicleInfo;
import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import com.sweetpotato.anywherewithyou.routing.repository.VehicleTypeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleTypeControllerTest {

    @Mock
    private VehicleTypeRepository repository;

    @InjectMocks
    private VehicleTypeController controller;

    @Test
    void listVehicleTypes_mapsEntitiesToVehicleInfoInOrderAndExcludesMinivan() {
        VehicleType microbus = VehicleType.builder()
                .id((short) 1)
                .code("MICROBUS")
                .nameEn("Microbus")
                .nameAr("مشروع")
                .color("#F4B400")
                .build();
        VehicleType minivan = VehicleType.builder()
                .id((short) 2)
                .code("MINIVAN")
                .nameEn("Minivan")
                .nameAr("تونايه")
                .color("#0F9D58")
                .build();
        VehicleType bus = VehicleType.builder()
                .id((short) 3)
                .code("BUS")
                .nameEn("Bus")
                .nameAr("أتوبيس")
                .color("#4285F4")
                .build();
        VehicleType train = VehicleType.builder()
                .id((short) 4)
                .code("TRAIN")
                .nameEn("Train / Metro")
                .nameAr("قطار / مترو")
                .color("#16A34A")
                .build();
        when(repository.findAll(Sort.by(Sort.Direction.ASC, "id")))
                .thenReturn(List.of(microbus, minivan, bus, train));

        List<VehicleInfo> result = controller.listVehicleTypes();

        assertThat(result).containsExactly(
                new VehicleInfo("MICROBUS", "Microbus", "مشروع", "#F4B400"),
                new VehicleInfo("BUS", "Bus", "أتوبيس", "#4285F4"),
                new VehicleInfo("TRAIN", "Train / Metro", "قطار / مترو", "#16A34A"));
    }
}

package com.sweetpotato.anywherewithyou.routing.controller;

import com.sweetpotato.anywherewithyou.routing.model.VehicleType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class VehicleTypeControllerTest {

    private final VehicleTypeController controller = new VehicleTypeController();

    @Test
    void listVehicleTypes_returnsSupportedTypesAndExcludesMinivan() {
        List<VehicleType> result = controller.listVehicleTypes();

        assertThat(result).containsExactly(
                VehicleType.MICROBUS,
                VehicleType.BUS,
                VehicleType.TRAIN);
    }
}

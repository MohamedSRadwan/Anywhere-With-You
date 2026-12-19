package com.sweetpotato.anywherewithyou.gesture.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.asset.model.AssetAccess;
import com.sweetpotato.anywherewithyou.asset.model.AssetStatus;
import com.sweetpotato.anywherewithyou.asset.service.AssetService;
import com.sweetpotato.anywherewithyou.gesture.dto.GestureDTO;
import com.sweetpotato.anywherewithyou.gesture.model.Gesture;

@ExtendWith(MockitoExtension.class)
class GestureMapperTest {
  @Mock
  private AssetService assetService;

  @Test
  void mapsTheUrlAllowedForTheRequestedAccessLevel() {
    Asset asset = asset();
    Gesture gesture = Gesture.builder().id(1L).asset(asset).build();
    when(assetService.urlFor(asset, false)).thenReturn(Optional.empty());
    when(assetService.urlFor(asset, true))
        .thenReturn(Optional.of("https://signed"));

    GestureMapper mapper = new GestureMapper(assetService);

    assertThat(mapper.toDto(gesture, false).url()).isNull();
    assertThat(mapper.toDto(gesture, true))
        .isEqualTo(new GestureDTO(1L, "https://signed", "image/png", 2048));
  }

  @Test
  void neverMapsAUrlForARemovedGesture() {
    Gesture gesture = Gesture.builder().id(1L).asset(asset())
        .removedAt(Instant.parse("2026-12-10T12:00:00Z")).build();

    assertThat(new GestureMapper(assetService).toDto(gesture, true).url())
        .isNull();

    verifyNoInteractions(assetService);
  }

  private static Asset asset() {
    return Asset.builder().id(9L).storageKey("assets/a.png")
        .contentType("image/png").sizeBytes(2048L).status(AssetStatus.READY)
        .access(AssetAccess.PRIVATE).build();
  }
}

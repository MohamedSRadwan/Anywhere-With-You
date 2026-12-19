package com.sweetpotato.anywherewithyou.gesture.mapper;

import org.springframework.stereotype.Component;

import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.asset.service.AssetService;
import com.sweetpotato.anywherewithyou.gesture.dto.GestureDTO;
import com.sweetpotato.anywherewithyou.gesture.model.Gesture;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class GestureMapper {
	private final AssetService assetService;

	public GestureDTO toDto(Gesture gesture, boolean canAccessPrivate) {
		Asset asset = gesture.getAsset();

		String url = gesture.isRemoved() ? null
				: assetService.urlFor(asset, canAccessPrivate).orElse(null);

		return new GestureDTO(gesture.getId(), url, asset.getContentType(),
				asset.getSizeBytes());
	}
}
package com.sweetpotato.anywherewithyou.asset.processing;

import org.springframework.stereotype.Component;
import com.sweetpotato.anywherewithyou.asset.config.AssetProperties;
import com.sweetpotato.anywherewithyou.asset.exception.AssetTooLargeException;
import com.sweetpotato.anywherewithyou.asset.model.ImageFormat;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class ImageProcessor implements AssetProcessor {
	private final AssetProperties properties;

	@Override
	public boolean supports(String contentType) {
		return ImageFormat.fromContentType(contentType).isPresent();
	}

	@Override
	public byte[] process(String contentType, byte[] data) {
		ImageFormat format = ImageFormat.fromContentType(contentType)
				.orElseThrow(() -> new IllegalArgumentException(
						"Unsupported content type: " + contentType));

		ImageDimensions.Size size = ImageDimensions.read(format, data);
		if (size.pixels() > properties.maximumImagePixels()) {
			throw new AssetTooLargeException("The image dimensions are too large ("
					+ size.width() + " x " + size.height() + ").");
		}

		return switch (format) {
			case JPEG -> JpegMetadataStripper.strip(data);
			case PNG -> PngMetadataStripper.strip(data);
			case WEBP -> WebpMetadataStripper.strip(data);
			case GIF -> data;
		};
	}
}

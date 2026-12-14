package com.sweetpotato.anywherewithyou.asset.service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.sweetpotato.anywherewithyou.asset.config.StorageProperties;
import com.sweetpotato.anywherewithyou.asset.exception.AssetTooLargeException;
import com.sweetpotato.anywherewithyou.asset.exception.InvalidAssetException;
import com.sweetpotato.anywherewithyou.asset.exception.UnsupportedAssetTypeException;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.asset.model.AssetAccess;
import com.sweetpotato.anywherewithyou.asset.model.AssetStatus;
import com.sweetpotato.anywherewithyou.asset.processing.AssetProcessor;
import com.sweetpotato.anywherewithyou.asset.repository.AssetRepository;
import com.sweetpotato.anywherewithyou.asset.storage.StorageService;
import com.sweetpotato.anywherewithyou.user.model.User;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class AssetService {
	private static final Logger log = LoggerFactory.getLogger(AssetService.class);

	private final AssetRepository assetRepository;
	private final StorageService storageService;
	private final List<AssetProcessor> processors;
	private final StorageProperties storageProperties;

	public Asset storePrivate(User uploader, AssetPolicy policy,
			MultipartFile file) {
		long size = file.getSize();
		if (size <= 0) {
			throw new InvalidAssetException("The uploaded file is empty.");
		}
		if (size > policy.maximumSize()) {
			throw new AssetTooLargeException("The file is too large. The limit is "
					+ (policy.maximumSize() / 1024) + " KB.");
		}

		byte[] data;
		try {
			data = file.getBytes();
		} catch (IOException exception) {
			throw new UncheckedIOException(exception);
		}

		ContentSniffer.DetectedType type = ContentSniffer
				.detect(Arrays.copyOf(data,
						Math.min(data.length, ContentSniffer.HEADER_LENGTH)))
				.filter(detected -> policy.allowedContentTypes()
						.contains(detected.contentType()))
				.orElseThrow(() -> new UnsupportedAssetTypeException(
						"Unsupported file type. The allowed file types are: "
								+ policy.allowedContentTypes().stream().sorted()
										.collect(Collectors.joining(", "))
								+ "."));

		byte[] stored = process(type.contentType(), data);

		String key = "assets/" + UUID.randomUUID() + "." + type.extension();
		Asset asset = assetRepository.save(Asset.builder().uploader(uploader)
				.storageKey(key).contentType(type.contentType())
				.sizeBytes((long) stored.length).build());

		try {
			storageService.put(AssetAccess.PRIVATE, key,
					new ByteArrayInputStream(stored), stored.length, type.contentType());
		} catch (RuntimeException exception) {
			discard(asset);
			throw exception;
		}

		return asset;
	}

	public void markReady(Long assetId) {
		if (assetRepository.markReady(assetId) == 0) {
			throw new InvalidAssetException(
					"The upload expired before it was saved. Please try again.");
		}
	}

	public void discard(Asset asset) {
		try {
			storageService.delete(AssetAccess.PRIVATE, asset.getStorageKey());
			assetRepository.deleteById(asset.getId());
		} catch (RuntimeException exception) {
			log.warn("Could not discard asset {}, cleanup will retry", asset.getId(),
					exception);
		}
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void requestPublish(Long assetId) {
		assetRepository.markPublishing(assetId);
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void markDeleting(Long assetId) {
		assetRepository.markDeleting(assetId);
	}

	public void completePublish(Asset asset) {
		if (asset.getStatus() != AssetStatus.PUBLISHING) {
			return;
		}

		storageService.publish(asset.getStorageKey());
		storageService.delete(AssetAccess.PRIVATE, asset.getStorageKey());
		assetRepository.markPublic(asset.getId());
	}

	public Optional<String> urlFor(Asset asset, boolean canAccessPrivate) {
		String key = asset.getStorageKey();

		return switch (asset.getStatus()) {
			case READY -> asset.getAccess() == AssetAccess.PUBLIC
					? Optional.of(storageService.publicUrl(key))
					: presignedUrlIf(canAccessPrivate, key);
			case PUBLISHING -> presignedUrlIf(canAccessPrivate, key);
			case PENDING, DELETING, DELETED -> Optional.empty();
		};
	}

	private Optional<String> presignedUrlIf(boolean allowed, String key) {
		return allowed ? Optional.of(
				storageService.presignedUrl(key, storageProperties.presignedUrlTtl()))
				: Optional.empty();
	}

	private byte[] process(String contentType, byte[] data) {
		return processors.stream()
				.filter(processor -> processor.supports(contentType)).findFirst()
				.map(processor -> processor.process(contentType, data)).orElse(data);
	}
}

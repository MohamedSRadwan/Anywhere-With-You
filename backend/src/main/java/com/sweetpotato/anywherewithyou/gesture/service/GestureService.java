package com.sweetpotato.anywherewithyou.gesture.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import com.sweetpotato.anywherewithyou.asset.model.Asset;
import com.sweetpotato.anywherewithyou.asset.model.AssetStatus;
import com.sweetpotato.anywherewithyou.asset.service.AssetPolicy;
import com.sweetpotato.anywherewithyou.asset.service.AssetService;
import com.sweetpotato.anywherewithyou.gesture.config.GestureProperties;
import com.sweetpotato.anywherewithyou.gesture.dto.GestureDTO;
import com.sweetpotato.anywherewithyou.gesture.exception.GestureInUseException;
import com.sweetpotato.anywherewithyou.gesture.exception.UploadQuotaExceededException;
import com.sweetpotato.anywherewithyou.gesture.model.Gesture;
import com.sweetpotato.anywherewithyou.gesture.repository.GestureRepository;
import com.sweetpotato.anywherewithyou.shared.exception.ResourceNotFoundException;
import com.sweetpotato.anywherewithyou.user.model.User;
import com.sweetpotato.anywherewithyou.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class GestureService {
	static final Set<String> ALLOWED_CONTENT_TYPES =
			Set.of("image/png", "image/jpeg", "image/gif", "image/webp");

	private final GestureRepository gestureRepository;
	private final UserRepository userRepository;
	private final AssetService assetService;
	private final GestureProperties properties;
	private final TransactionTemplate transactionTemplate;
	private final Clock clock;

	public GestureDTO upload(UUID uploaderId, MultipartFile file) {
		User uploader = userRepository.findById(uploaderId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		long unattached = gestureRepository.countUnattachedByUploader(uploaderId);
		if (unattached >= properties.maximumUnattached()) {
			throw new UploadQuotaExceededException("You have "
					+ properties.maximumUnattached() + " uploads that are not used by "
					+ "any route revision yet. Use or wait for them to expire "
					+ "before uploading more.");
		}

		AssetPolicy policy = new AssetPolicy(ALLOWED_CONTENT_TYPES,
				properties.maximumSize().toBytes());

		Asset asset = assetService.storePrivate(uploader, policy, file);

		Gesture gesture;
		try {
			gesture = transactionTemplate.execute(status -> {
				assetService.markReady(asset.getId());

				return gestureRepository.save(Gesture.builder().asset(asset).build());
			});
		} catch (RuntimeException exception) {
			assetService.discard(asset);
			throw exception;
		}

		asset.setStatus(AssetStatus.READY);

		return toDto(gesture, true);
	}

	@Transactional
	public void deleteOwnUnattached(Long gestureId, UUID uploaderId) {
		Gesture gesture = gestureRepository
				.findByIdAndRemovedAtIsNullAndAsset_Uploader_Id(gestureId, uploaderId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Gesture not found: " + gestureId));

		if (!deleteIfUnattached(gesture)) {
			throw new GestureInUseException("This gesture is used by a route "
					+ "revision and cannot be deleted.");
		}
	}

	@Transactional
	public boolean deleteIfUnattached(Gesture gesture) {
		if (gestureRepository.deleteIfUnattached(gesture.getId()) == 0) {
			return false;
		}

		assetService.markDeleting(gesture.getAsset().getId());

		return true;
	}


	@Transactional(readOnly = true)
	public Gesture requireOwnedGesture(Long gestureId, UUID uploaderId) {
		return gestureRepository
				.findByIdAndRemovedAtIsNullAndAsset_Uploader_Id(gestureId, uploaderId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Gesture not found: " + gestureId));
	}

	@Transactional(readOnly = true)
	public Gesture requireActiveGesture(Long gestureId) {
		return gestureRepository.findByIdAndRemovedAtIsNull(gestureId).orElseThrow(
				() -> new ResourceNotFoundException("Gesture not found: " + gestureId));
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void requestPublish(Long gestureId) {
		gestureRepository.findByIdAndRemovedAtIsNull(gestureId).ifPresent(
				gesture -> assetService.requestPublish(gesture.getAsset().getId()));
	}

	@Transactional
	public void remove(Long gestureId, UUID moderatorId) {
		Gesture gesture = gestureRepository.findById(gestureId).orElseThrow(
				() -> new ResourceNotFoundException("Gesture not found: " + gestureId));

		if (gesture.isRemoved()) {
			return;
		}

		User moderator = userRepository.findById(moderatorId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));

		gesture.setRemovedAt(Instant.now(clock));
		gesture.setRemover(moderator);
		assetService.markDeleting(gesture.getAsset().getId());
	}

	public GestureDTO toDto(Gesture gesture, boolean canAccessPrivate) {
		Asset asset = gesture.getAsset();

		String url = gesture.isRemoved() ? null
				: assetService.urlFor(asset, canAccessPrivate).orElse(null);

		return new GestureDTO(gesture.getId(), url, asset.getContentType(),
				asset.getSizeBytes());
	}
}

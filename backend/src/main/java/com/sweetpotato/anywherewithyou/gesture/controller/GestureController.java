package com.sweetpotato.anywherewithyou.gesture.controller;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.sweetpotato.anywherewithyou.gesture.dto.GestureDTO;
import com.sweetpotato.anywherewithyou.gesture.service.GestureService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/gestures")
public class GestureController {
	private final GestureService gestureService;

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<GestureDTO> upload(Authentication authentication,
			@RequestParam("file") MultipartFile file) {
		UUID uploaderId = UUID.fromString(authentication.getName());

		GestureDTO gesture = gestureService.upload(uploaderId, file);

		return ResponseEntity.status(HttpStatus.CREATED).body(gesture);
	}

	@DeleteMapping("/{gestureId}")
	public ResponseEntity<Void> delete(Authentication authentication,
			@PathVariable Long gestureId) {
		UUID uploaderId = UUID.fromString(authentication.getName());

		gestureService.deleteOwnUnattached(gestureId, uploaderId);

		return ResponseEntity.noContent().build();
	}
}

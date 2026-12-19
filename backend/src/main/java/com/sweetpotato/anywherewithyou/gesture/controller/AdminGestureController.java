package com.sweetpotato.anywherewithyou.gesture.controller;

import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.sweetpotato.anywherewithyou.gesture.service.GestureService;
import lombok.RequiredArgsConstructor;

@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
@RequiredArgsConstructor
@RestController
@RequestMapping("/admin/gestures")
public class AdminGestureController {
	private final GestureService gestureService;

	@DeleteMapping("/{gestureId}")
	public ResponseEntity<Void> remove(@PathVariable Long gestureId,
			Authentication authentication) {
		UUID moderatorId = UUID.fromString(authentication.getName());

		gestureService.remove(gestureId, moderatorId);

		return ResponseEntity.noContent().build();
	}
}

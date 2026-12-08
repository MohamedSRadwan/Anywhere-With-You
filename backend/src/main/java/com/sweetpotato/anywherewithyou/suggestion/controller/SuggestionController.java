package com.sweetpotato.anywherewithyou.suggestion.controller;

import com.sweetpotato.anywherewithyou.suggestion.dto.SuggestionDTO;
import com.sweetpotato.anywherewithyou.suggestion.service.SuggestionService;

import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/suggestions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
public class SuggestionController {
    private static final Logger logger = LoggerFactory.getLogger(SuggestionController.class);
    private final SuggestionService suggestionService;

    @GetMapping("/all")
    public ResponseEntity<Page<SuggestionDTO>> getAllSuggestions(Pageable pageable) {
        logger.info("Fetching all suggestions");
        return ResponseEntity.ok(suggestionService.getPendingSuggestions(pageable));
    }

    @PostMapping("/{suggestionId}/approve")
    public ResponseEntity<SuggestionDTO> approveSuggestion(Authentication authentication, @PathVariable Long suggestionId) {
        logger.info("Approving suggestion with ID: {}", suggestionId);
        return ResponseEntity.ok(suggestionService.approveSuggestion(
            getUserIdFromAuthentication(authentication), suggestionId));
    }

    @PostMapping("/{suggestionId}/reject")
    public ResponseEntity<SuggestionDTO> rejectSuggestion(Authentication authentication, @PathVariable Long suggestionId, @Valid @RequestBody String rejectionReason) {
        logger.info("Rejecting suggestion with ID: {}", suggestionId);
        return ResponseEntity.ok(suggestionService.rejectSuggestion(
            getUserIdFromAuthentication(authentication), suggestionId, rejectionReason));
    }

    private UUID getUserIdFromAuthentication(Authentication authentication) {
		return UUID.fromString(authentication.getName());
	}

}
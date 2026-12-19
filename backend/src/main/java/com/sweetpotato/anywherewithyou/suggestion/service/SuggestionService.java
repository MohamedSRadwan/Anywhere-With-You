package com.sweetpotato.anywherewithyou.suggestion.service;

import com.sweetpotato.anywherewithyou.suggestion.dto.SuggestionDTO;
import com.sweetpotato.anywherewithyou.suggestion.mapper.SuggestionMapper;
import com.sweetpotato.anywherewithyou.suggestion.model.Suggestion;
import com.sweetpotato.anywherewithyou.suggestion.model.SuggestionStatus;
import com.sweetpotato.anywherewithyou.suggestion.repository.SuggestionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SuggestionService {

    private final SuggestionRepository suggestionRepository;
    private final SuggestionMapper suggestionMapper;

    public Page<SuggestionDTO> getPendingSuggestions(Pageable pageable) {
        return suggestionRepository.findAllByStatus(SuggestionStatus.PENDING, pageable)
                .map(suggestionMapper::toDTO);
    }

    public SuggestionDTO approveSuggestion(UUID userId, Long suggestionId) {
        Suggestion suggestion = suggestionRepository.findById(suggestionId).orElse(null);
        if (suggestion != null) {
            suggestion.setStatus(SuggestionStatus.APPROVED);
            return suggestionMapper.toDTO(suggestionRepository.save(suggestion));
        }
        return null;
    }

    public SuggestionDTO rejectSuggestion(UUID userId, Long suggestionId, String rejectionReason) {
        Suggestion suggestion = suggestionRepository.findById(suggestionId).orElse(null);
        if (suggestion != null) {
            suggestion.setStatus(SuggestionStatus.REJECTED);
            suggestion.setRejectionReason(rejectionReason);
            return suggestionMapper.toDTO(suggestionRepository.save(suggestion));
        }
        return null;
    }


}
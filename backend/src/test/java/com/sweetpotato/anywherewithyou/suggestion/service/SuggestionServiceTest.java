package com.sweetpotato.anywherewithyou.suggestion.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.sweetpotato.anywherewithyou.suggestion.dto.SuggestionDTO;
import com.sweetpotato.anywherewithyou.suggestion.mapper.SuggestionMapper;
import com.sweetpotato.anywherewithyou.suggestion.model.Suggestion;
import com.sweetpotato.anywherewithyou.suggestion.model.SuggestionStatus;
import com.sweetpotato.anywherewithyou.suggestion.repository.SuggestionRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class SuggestionServiceTest {
    private static final UUID REVIEWER_ID =
            UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");
    private static final Long SUGGESTION_ID = 42L;

    @Mock
    private SuggestionRepository suggestionRepository;

    @Mock
    private SuggestionMapper suggestionMapper;

    @InjectMocks
    private SuggestionService service;

    @Test
    void returnsPendingSuggestionsAsDtos() {
        Pageable pageable = PageRequest.of(0, 10);
        Suggestion suggestion = Suggestion.builder().id(SUGGESTION_ID).build();
        SuggestionDTO dto = dto(SuggestionStatus.PENDING);
        when(suggestionRepository.findAllByStatus(SuggestionStatus.PENDING, pageable))
                .thenReturn(new PageImpl<>(List.of(suggestion), pageable, 1));
        when(suggestionMapper.toDTO(suggestion)).thenReturn(dto);

        Page<SuggestionDTO> result = service.getPendingSuggestions(pageable);

        assertThat(result.getContent()).containsExactly(dto);
        verify(suggestionRepository).findAllByStatus(SuggestionStatus.PENDING, pageable);
        verify(suggestionMapper).toDTO(suggestion);
    }

    @Test
    void approvesAndSavesAnExistingSuggestion() {
        Suggestion suggestion = Suggestion.builder().id(SUGGESTION_ID).build();
        SuggestionDTO dto = dto(SuggestionStatus.APPROVED);
        when(suggestionRepository.findById(SUGGESTION_ID))
                .thenReturn(Optional.of(suggestion));
        when(suggestionRepository.save(suggestion)).thenReturn(suggestion);
        when(suggestionMapper.toDTO(suggestion)).thenReturn(dto);

        SuggestionDTO result =
                service.approveSuggestion(REVIEWER_ID, SUGGESTION_ID);

        assertThat(result).isSameAs(dto);
        assertThat(suggestion.getStatus()).isEqualTo(SuggestionStatus.APPROVED);
        verify(suggestionRepository).save(suggestion);
        verify(suggestionMapper).toDTO(suggestion);
    }

    @Test
    void returnsNullWhenApprovingAnUnknownSuggestion() {
        when(suggestionRepository.findById(SUGGESTION_ID))
                .thenReturn(Optional.empty());

        assertThat(service.approveSuggestion(REVIEWER_ID, SUGGESTION_ID))
                .isNull();

        verify(suggestionRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(suggestionMapper);
    }

    @Test
    void rejectsAndSavesAnExistingSuggestionWithItsReason() {
        String rejectionReason = "Insufficient evidence";
        Suggestion suggestion = Suggestion.builder().id(SUGGESTION_ID).build();
        SuggestionDTO dto = dto(SuggestionStatus.REJECTED);
        when(suggestionRepository.findById(SUGGESTION_ID))
                .thenReturn(Optional.of(suggestion));
        when(suggestionRepository.save(suggestion)).thenReturn(suggestion);
        when(suggestionMapper.toDTO(suggestion)).thenReturn(dto);

        SuggestionDTO result = service.rejectSuggestion(
                REVIEWER_ID, SUGGESTION_ID, rejectionReason);

        assertThat(result).isSameAs(dto);
        assertThat(suggestion.getStatus()).isEqualTo(SuggestionStatus.REJECTED);
        assertThat(suggestion.getRejectionReason()).isEqualTo(rejectionReason);
        verify(suggestionRepository).save(suggestion);
        verify(suggestionMapper).toDTO(suggestion);
    }

    @Test
    void returnsNullWhenRejectingAnUnknownSuggestion() {
        when(suggestionRepository.findById(SUGGESTION_ID))
                .thenReturn(Optional.empty());

        assertThat(service.rejectSuggestion(
                REVIEWER_ID, SUGGESTION_ID, "Reason")).isNull();

        verify(suggestionRepository, never()).save(org.mockito.ArgumentMatchers.any());
        verifyNoInteractions(suggestionMapper);
    }

    private SuggestionDTO dto(SuggestionStatus status) {
        return new SuggestionDTO(
                SUGGESTION_ID, REVIEWER_ID, 10L, 3L, "name", "\"New name\"", status,
                java.time.Instant.parse("2026-12-01T10:00:00Z"));
    }
}

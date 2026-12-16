package com.sweetpotato.anywherewithyou.suggestion.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.sweetpotato.anywherewithyou.suggestion.dto.SuggestionDTO;
import com.sweetpotato.anywherewithyou.suggestion.model.SuggestionStatus;
import com.sweetpotato.anywherewithyou.suggestion.service.SuggestionService;
import java.util.List;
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
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RequestMapping;

@ExtendWith(MockitoExtension.class)
class SuggestionControllerTest {
    private static final UUID USER_ID =
            UUID.fromString("5b9cbb28-e112-46f2-8591-ceb2bbdba95c");
    private static final Long SUGGESTION_ID = 42L;

    @Mock
    private SuggestionService suggestionService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private SuggestionController controller;

    @Test
    void mapsSuggestionsAtTheFrontendApiPath() {
        RequestMapping mapping =
                SuggestionController.class.getAnnotation(RequestMapping.class);

        assertThat(mapping.value()).containsExactly("/suggestions");
    }

    @Test
    void getsSuggestionsUsingTheRequestedPage() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<SuggestionDTO> suggestions =
                new PageImpl<>(List.of(dto(SuggestionStatus.PENDING)), pageable, 1);
        when(suggestionService.getPendingSuggestions(pageable)).thenReturn(suggestions);

        var response = controller.getAllSuggestions(pageable);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(suggestions);
        verify(suggestionService).getPendingSuggestions(pageable);
    }

    @Test
    void returnsAnEmptyPageWhenNoSuggestionsArePending() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<SuggestionDTO> emptyPage = Page.empty(pageable);
        when(suggestionService.getPendingSuggestions(pageable)).thenReturn(emptyPage);

        var response = controller.getAllSuggestions(pageable);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(emptyPage);
        assertThat(response.getBody().getContent()).isEmpty();
        verify(suggestionService).getPendingSuggestions(pageable);
    }

    @Test
    void approvesSuggestionForAuthenticatedUser() {
        SuggestionDTO dto = dto(SuggestionStatus.APPROVED);
        when(authentication.getName()).thenReturn(USER_ID.toString());
        when(suggestionService.approveSuggestion(USER_ID, SUGGESTION_ID))
                .thenReturn(dto);

        var response = controller.approveSuggestion(authentication, SUGGESTION_ID);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dto);
        verify(suggestionService).approveSuggestion(USER_ID, SUGGESTION_ID);
    }

    @Test
    void rejectsSuggestionForAuthenticatedUserWithReason() {
        String rejectionReason = "Insufficient evidence";
        SuggestionDTO dto = dto(SuggestionStatus.REJECTED);
        when(authentication.getName()).thenReturn(USER_ID.toString());
        when(suggestionService.rejectSuggestion(
                USER_ID, SUGGESTION_ID, rejectionReason)).thenReturn(dto);

        var response = controller.rejectSuggestion(
                authentication, SUGGESTION_ID, rejectionReason);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isSameAs(dto);
        verify(suggestionService).rejectSuggestion(
                USER_ID, SUGGESTION_ID, rejectionReason);
    }

    @Test
    void rejectsMalformedAuthenticatedUserIdBeforeCallingService() {
        when(authentication.getName()).thenReturn("not-a-uuid");

        assertThatThrownBy(() ->
                controller.approveSuggestion(authentication, SUGGESTION_ID))
                .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(suggestionService);
    }

    private SuggestionDTO dto(SuggestionStatus status) {
        return new SuggestionDTO(
                SUGGESTION_ID, USER_ID, 10L, 3L, "name", "\"New name\"", status,
                java.time.Instant.parse("2026-12-01T10:00:00Z"));
    }
}

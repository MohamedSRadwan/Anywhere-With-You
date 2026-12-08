package com.sweetpotato.anywherewithyou.suggestion.dto;

import com.sweetpotato.anywherewithyou.suggestion.model.Suggestion;
import com.sweetpotato.anywherewithyou.suggestion.model.SuggestionStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SuggestionDTO {
    private Long id;
    private String suggesterId;
    private Long routeId;
    private Long baseRevisionId;
    private String fieldName;
    private String proposedValue; // Store JSON as String
    private SuggestionStatus status;
}
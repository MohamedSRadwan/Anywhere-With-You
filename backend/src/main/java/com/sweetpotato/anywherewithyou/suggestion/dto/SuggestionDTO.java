package com.sweetpotato.anywherewithyou.suggestion.dto;

import com.sweetpotato.anywherewithyou.suggestion.model.SuggestionStatus;
import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SuggestionDTO {
    private Long id;
    private UUID suggesterId;
    private Long routeId;
    private Long baseRevisionId;
    private String fieldName;
    private String proposedValue; // Store JSON as String
    private SuggestionStatus status;
    private Instant createdAt;
}
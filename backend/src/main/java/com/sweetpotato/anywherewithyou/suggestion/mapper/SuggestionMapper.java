package com.sweetpotato.anywherewithyou.suggestion.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sweetpotato.anywherewithyou.suggestion.dto.SuggestionDTO;
import com.sweetpotato.anywherewithyou.suggestion.model.Suggestion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SuggestionMapper {
    ObjectMapper JSON_MAPPER = new ObjectMapper();

    @Mapping(target = "suggesterId", source = "suggester.id")
    @Mapping(target = "routeId", source = "route.id")
    @Mapping(target = "baseRevisionId", source = "baseRevision.id")
    SuggestionDTO toDTO(Suggestion suggestion);
    Suggestion toEntity(SuggestionDTO suggestionDTO);

    default String map(JsonNode value) {
        return value == null ? null : value.toString();
    }

    default JsonNode map(String value) {
        if (value == null) {
            return null;
        }
        try {
            return JSON_MAPPER.readTree(value);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("proposedValue must be valid JSON", exception);
        }
    }
}
package com.sweetpotato.anywherewithyou.suggestion.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class SuggestionMapperTest {
    private final SuggestionMapper mapper = Mappers.getMapper(SuggestionMapper.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void mapsJsonNodeToJsonString() throws Exception {
        JsonNode value = objectMapper.readTree("{\"name\":\"New route\"}");

        assertEquals("{\"name\":\"New route\"}", mapper.map(value));
    }

    @Test
    void mapsJsonStringToJsonNode() throws Exception {
        JsonNode expected = objectMapper.readTree("{\"name\":\"New route\"}");

        assertEquals(expected, mapper.map("{\"name\":\"New route\"}"));
    }

    @Test
    void rejectsInvalidJsonStrings() {
        assertThrows(IllegalArgumentException.class, () -> mapper.map("not valid JSON"));
    }
}

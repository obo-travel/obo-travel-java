package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;

/**
 * The result of {@code search_destinations}. {@code candidates} is filled from {@code destinations} when the server sent that list instead, as it does without a query.
 *
 * <p>Every field may be null. Unknown fields are ignored; {@code raw()} keeps
 * the whole structured answer, so new server fields can be read from it.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record DestinationSearch(
        String query,
        String translatedQuery,
        Boolean incomplete,
        List<DestinationCandidate> candidates,
        Boolean ambiguous,
        Integer count,
        String note,
        @JacksonInject(value = "obo-travel.raw", useInput = OptBoolean.FALSE) JsonNode raw) {
}

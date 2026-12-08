package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;
import java.util.Map;

/**
 * The result of {@code compare_hotels}. {@code winners} maps a category such as {@code cheapest} to a hotel id.
 *
 * <p>Every field may be null. Unknown fields are ignored; {@code raw()} keeps
 * the whole structured answer, so new server fields can be read from it.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record HotelComparison(
        List<ComparisonRow> comparison,
        Map<String, String> winners,
        List<String> sharedAmenities,
        @JacksonInject(value = "obo-travel.raw", useInput = OptBoolean.FALSE) JsonNode raw) {
}

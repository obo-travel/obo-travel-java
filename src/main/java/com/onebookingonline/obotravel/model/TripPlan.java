package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;
import java.util.List;

/**
 * The result of {@code plan_trips}. {@code budget} is a money object in current answers; older ones sent a number, so it is kept as JSON.
 *
 * <p>Every field may be null. Unknown fields are ignored; {@code raw()} keeps
 * the whole structured answer, so new server fields can be read from it.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record TripPlan(
        JsonNode budget,
        List<TripOffer> offers,
        String plannerUrl,
        BigDecimal minPriceFound,
        Boolean relaxed,
        @JacksonInject(value = "obo-travel.raw", useInput = OptBoolean.FALSE) JsonNode raw) {
}

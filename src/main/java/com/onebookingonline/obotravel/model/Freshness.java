package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;

/**
 * How old a price is. {@code source} is {@code live} or {@code cache}; the other two may be null.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Freshness(
        String quotedAt,
        BigDecimal ageSeconds,
        String source) {
}

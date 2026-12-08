package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;

/**
 * One upcoming weekend. Its price is indicative, from tracked prices: confirm it with a live search.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Weekend(
        String checkIn,
        String checkOut,
        String label,
        Price price,
        BigDecimal savingPct,
        String searchUrl) {
}

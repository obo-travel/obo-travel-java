package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;

/**
 * One hotel of a comparison.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record ComparisonRow(
        String hotelId,
        Boolean available,
        Money total,
        Money nightly,
        BigDecimal totalUsd,
        Money cheapestRefundableTotal,
        String cheapestOfferId,
        String bookingUrl,
        Freshness freshness) {
}

package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;
import java.util.List;

/**
 * The price block used across results. {@code taxesIncluded} and {@code feesIncluded} are null when unknown.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Price(
        Money total,
        Money nightly,
        BigDecimal totalUsd,
        BigDecimal nightlyUsd,
        Boolean taxesIncluded,
        Boolean feesIncluded,
        List<ExtraCharge> extraCharges,
        String inclusionsNote) {
    /** Prints the total, such as {@code 300 USD}, or an empty string when there is none. */
    public String text() {
        return total == null ? "" : total.text();
    }
}

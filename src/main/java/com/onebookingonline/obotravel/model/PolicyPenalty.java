package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;

/**
 * One step of a cancellation fee schedule. {@code kind} is fixed, percent or nights.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record PolicyPenalty(
        String from,
        String to,
        String kind,
        BigDecimal feeUsd,
        BigDecimal feePercent,
        BigDecimal feeNights,
        BigDecimal fee,
        String feeCurrency,
        Money feeMoney) {
}

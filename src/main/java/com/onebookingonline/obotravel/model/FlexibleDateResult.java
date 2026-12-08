package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;

/**
 * One stay inside the window.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record FlexibleDateResult(
        String checkIn,
        String checkOut,
        Integer nights,
        Price price,
        BigDecimal savingsVsMedian,
        HotelRef hotel,
        String searchUrl,
        String bookingUrl,
        Freshness freshness) {
}

package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;

/**
 * One stay that fits the budget.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record TripOffer(
        String hotelId,
        String name,
        String city,
        String country,
        String checkIn,
        String checkOut,
        BigDecimal totalPrice,
        BigDecimal perNight,
        Price price,
        BigDecimal leftover,
        String currency,
        Boolean overBudget,
        String why,
        String photoUrl,
        String bookingUrl) {
}

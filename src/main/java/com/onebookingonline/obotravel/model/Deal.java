package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;

/**
 * One low priced short stay.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record Deal(
        String checkIn,
        String checkOut,
        String hotelId,
        String hotel,
        BigDecimal stars,
        String board,
        String mealPlan,
        String freeCancellationUntil,
        Price price,
        String bookingUrl) {
}

package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;

/**
 * One hotel of a search.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record HotelResult(
        String hotelId,
        String name,
        BigDecimal stars,
        String city,
        String country,
        String countryCode,
        BigDecimal distanceKm,
        GuestRating guestRating,
        Price price,
        String board,
        String freeCancellationUntil,
        Boolean refundableAvailable,
        Boolean breakfastAvailable,
        String bookingUrl,
        String hotelUrl,
        String photoUrl,
        Freshness freshness,
        Recommendation recommendation) {
}

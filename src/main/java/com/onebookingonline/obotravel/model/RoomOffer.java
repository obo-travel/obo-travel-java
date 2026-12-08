package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

/**
 * One bookable room offer. {@code offerId} expires after about 30 minutes.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record RoomOffer(
        String offerId,
        String room,
        String roomName,
        String board,
        String mealPlan,
        Price price,
        Boolean refundable,
        String freeCancellationUntil,
        Cancellation cancellation,
        Payment payment,
        Availability availability,
        Freshness freshness,
        String bookingUrl) {
}

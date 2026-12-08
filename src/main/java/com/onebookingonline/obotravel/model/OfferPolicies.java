package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;
import java.util.List;

/**
 * The result of {@code get_offer_policies}.
 *
 * <p>Every field may be null. Unknown fields are ignored; {@code raw()} keeps
 * the whole structured answer, so new server fields can be read from it.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record OfferPolicies(
        String offerId,
        HotelRef hotel,
        String room,
        String board,
        String mealPlan,
        String checkIn,
        String checkOut,
        Integer nights,
        ConfirmedPrice confirmedPrice,
        Price price,
        Boolean priceChangedSinceSearch,
        String currency,
        Boolean freeCancellation,
        String freeCancellationUntil,
        Cancellation cancellation,
        List<PolicyPenalty> penalties,
        List<String> restrictions,
        Payment payment,
        String note,
        String bookingUrl,
        @JacksonInject(value = "obo-travel.raw", useInput = OptBoolean.FALSE) JsonNode raw) {
    /** The price confirmed just now. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record ConfirmedPrice(
            BigDecimal totalPrice,
            BigDecimal perNight,
            String currency,
            BigDecimal totalPriceUsd,
            BigDecimal perNightUsd) {
    }
}

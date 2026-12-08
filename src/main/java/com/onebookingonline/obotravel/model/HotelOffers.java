package com.onebookingonline.obotravel.model;

import com.fasterxml.jackson.annotation.JacksonInject;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.OptBoolean;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.util.List;

/**
 * The result of {@code get_hotel_offers}.
 *
 * <p>Every field may be null. Unknown fields are ignored; {@code raw()} keeps
 * the whole structured answer, so new server fields can be read from it.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record HotelOffers(
        HotelRef hotel,
        List<RoomOffer> offers,
        Boolean available,
        String bookingUrl,
        Freshness freshness,
        Summary summary,
        String offerExpiresAt,
        @JacksonInject(value = "obo-travel.raw", useInput = OptBoolean.FALSE) JsonNode raw) {
    /** The cheapest totals of the offers. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Summary(
            Money cheapestTotal,
            Money cheapestRefundableTotal) {
    }
}

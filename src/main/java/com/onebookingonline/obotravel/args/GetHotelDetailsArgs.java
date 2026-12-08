package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Arguments of {@code get_hotel_details}. {@code hotel_id} is required.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GetHotelDetailsArgs(
        @JsonProperty("hotel_id") String hotelId) {

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link GetHotelDetailsArgs}. Every setter is optional. */
    public static final class Builder {
        private String hotelId;

        private Builder() {
        }

        /** From an earlier result; pass it back exactly as received. */
        public Builder hotelId(String value) {
            this.hotelId = value;
            return this;
        }

        /** Returns the arguments. */
        public GetHotelDetailsArgs build() {
            return new GetHotelDetailsArgs(hotelId);
        }
    }
}

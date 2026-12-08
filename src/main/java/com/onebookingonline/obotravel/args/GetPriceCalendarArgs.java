package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Arguments of {@code get_price_calendar} (live). {@code hotel_id} and {@code start_date} are required.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GetPriceCalendarArgs(
        @JsonProperty("hotel_id") String hotelId,
        @JsonProperty("start_date") String startDate,
        @JsonProperty("end_date") String endDate,
        @JsonProperty("adults") Integer adults,
        @JsonProperty("currency") String currency) {

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link GetPriceCalendarArgs}. Every setter is optional. */
    public static final class Builder {
        private String hotelId;
        private String startDate;
        private String endDate;
        private Integer adults;
        private String currency;

        private Builder() {
        }

        public Builder hotelId(String value) {
            this.hotelId = value;
            return this;
        }

        /** The first night, YYYY-MM-DD. */
        public Builder startDate(String value) {
            this.startDate = value;
            return this;
        }

        /** The last night, exclusive. */
        public Builder endDate(String value) {
            this.endDate = value;
            return this;
        }

        public Builder adults(int value) {
            this.adults = value;
            return this;
        }

        public Builder currency(String value) {
            this.currency = value;
            return this;
        }

        /** Returns the arguments. */
        public GetPriceCalendarArgs build() {
            return new GetPriceCalendarArgs(hotelId, startDate, endDate, adults, currency);
        }
    }
}

package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Arguments of {@code find_cheapest_weekends}. Give a destination or a destination id.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record FindCheapestWeekendsArgs(
        @JsonProperty("destination") String destination,
        @JsonProperty("destination_id") String destinationId,
        @JsonProperty("weeks") Integer weeks,
        @JsonProperty("currency") String currency) {

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link FindCheapestWeekendsArgs}. Every setter is optional. */
    public static final class Builder {
        private String destination;
        private String destinationId;
        private Integer weeks;
        private String currency;

        private Builder() {
        }

        public Builder destination(String value) {
            this.destination = value;
            return this;
        }

        public Builder destinationId(String value) {
            this.destinationId = value;
            return this;
        }

        /** 1 to 26, default 12. */
        public Builder weeks(int value) {
            this.weeks = value;
            return this;
        }

        public Builder currency(String value) {
            this.currency = value;
            return this;
        }

        /** Returns the arguments. */
        public FindCheapestWeekendsArgs build() {
            return new FindCheapestWeekendsArgs(destination, destinationId, weeks, currency);
        }
    }
}

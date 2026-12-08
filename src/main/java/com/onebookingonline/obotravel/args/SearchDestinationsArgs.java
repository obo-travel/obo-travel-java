package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Arguments of {@code search_destinations}. Nothing is required: without a query the answer lists covered cities.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SearchDestinationsArgs(
        @JsonProperty("query") String query,
        @JsonProperty("country") String country,
        @JsonProperty("latitude") Double latitude,
        @JsonProperty("longitude") Double longitude,
        @JsonProperty("limit") Integer limit) {

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link SearchDestinationsArgs}. Every setter is optional. */
    public static final class Builder {
        private String query;
        private String country;
        private Double latitude;
        private Double longitude;
        private Integer limit;

        private Builder() {
        }

        /** 2 to 80 characters in any language. */
        public Builder query(String value) {
            this.query = value;
            return this;
        }

        /** An ISO 3166-1 alpha-2 code. */
        public Builder country(String value) {
            this.country = value;
            return this;
        }

        public Builder latitude(double value) {
            this.latitude = value;
            return this;
        }

        public Builder longitude(double value) {
            this.longitude = value;
            return this;
        }

        /** 1 to 12, default 8. */
        public Builder limit(int value) {
            this.limit = value;
            return this;
        }

        /** Returns the arguments. */
        public SearchDestinationsArgs build() {
            return new SearchDestinationsArgs(query, country, latitude, longitude, limit);
        }
    }
}

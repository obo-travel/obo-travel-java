package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Arguments of {@code list_brand_hotels}. {@code brand} is required.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ListBrandHotelsArgs(
        @JsonProperty("brand") String brand,
        @JsonProperty("country") String country,
        @JsonProperty("region") String region,
        @JsonProperty("currency") String currency) {

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link ListBrandHotelsArgs}. Every setter is optional. */
    public static final class Builder {
        private String brand;
        private String country;
        private String region;
        private String currency;

        private Builder() {
        }

        public Builder brand(String value) {
            this.brand = value;
            return this;
        }

        /** An ISO 3166-1 alpha-2 code or the English name. */
        public Builder country(String value) {
            this.country = value;
            return this;
        }

        /** europe, middle-east, asia-pacific, americas or africa. */
        public Builder region(String value) {
            this.region = value;
            return this;
        }

        public Builder currency(String value) {
            this.currency = value;
            return this;
        }

        /** Returns the arguments. */
        public ListBrandHotelsArgs build() {
            return new ListBrandHotelsArgs(brand, country, region, currency);
        }
    }
}

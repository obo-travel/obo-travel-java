package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Arguments of {@code get_offer_policies} (live). {@code offer_id} is required.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GetOfferPoliciesArgs(
        @JsonProperty("offer_id") String offerId,
        @JsonProperty("currency") String currency) {

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link GetOfferPoliciesArgs}. Every setter is optional. */
    public static final class Builder {
        private String offerId;
        private String currency;

        private Builder() {
        }

        /** 24 hex characters from {@code get_hotel_offers}; it expires after about 30 minutes. */
        public Builder offerId(String value) {
            this.offerId = value;
            return this;
        }

        public Builder currency(String value) {
            this.currency = value;
            return this;
        }

        /** Returns the arguments. */
        public GetOfferPoliciesArgs build() {
            return new GetOfferPoliciesArgs(offerId, currency);
        }
    }
}

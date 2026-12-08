package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Arguments of {@code get_trip_ideas}. Leave the theme out to list the themes.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GetTripIdeasArgs(
        @JsonProperty("theme") String theme) {

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link GetTripIdeasArgs}. Every setter is optional. */
    public static final class Builder {
        private String theme;

        private Builder() {
        }

        public Builder theme(String value) {
            this.theme = value;
            return this;
        }

        /** Returns the arguments. */
        public GetTripIdeasArgs build() {
            return new GetTripIdeasArgs(theme);
        }
    }
}

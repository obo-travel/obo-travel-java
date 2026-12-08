package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

/**
 * Arguments of {@code plan_trips} (live). {@code budget} is required, for the whole stay.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PlanTripsArgs(
        @JsonProperty("budget") BigDecimal budget,
        @JsonProperty("currency") String currency,
        @JsonProperty("travellers") Integer travellers,
        @JsonProperty("children") Integer children,
        @JsonProperty("child_ages") List<Integer> childAges,
        @JsonProperty("rooms") Integer rooms,
        @JsonProperty("nights") Integer nights,
        @JsonProperty("when") String when,
        @JsonProperty("min_stars") Integer minStars,
        @JsonProperty("flex_nights") Boolean flexNights,
        @JsonProperty("board") String board,
        @JsonProperty("refundable_only") Boolean refundableOnly,
        @JsonProperty("vibes") List<String> vibes,
        @JsonProperty("destinations") List<String> destinations,
        @JsonProperty("near_lat") Double nearLat,
        @JsonProperty("near_lng") Double nearLng,
        @JsonProperty("radius_km") Integer radiusKm,
        @JsonProperty("near_label") String nearLabel,
        @JsonProperty("free_text") String freeText) {

    /** Copies the lists, so the arguments cannot change after they are built. */
    public PlanTripsArgs {
        childAges = childAges == null ? null : List.copyOf(childAges);
        vibes = vibes == null ? null : List.copyOf(vibes);
        destinations = destinations == null ? null : List.copyOf(destinations);
    }

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link PlanTripsArgs}. Every setter is optional. */
    public static final class Builder {
        private BigDecimal budget;
        private String currency;
        private Integer travellers;
        private Integer children;
        private List<Integer> childAges;
        private Integer rooms;
        private Integer nights;
        private String when;
        private Integer minStars;
        private Boolean flexNights;
        private String board;
        private Boolean refundableOnly;
        private List<String> vibes;
        private List<String> destinations;
        private Double nearLat;
        private Double nearLng;
        private Integer radiusKm;
        private String nearLabel;
        private String freeText;

        private Builder() {
        }

        /** The total budget. */
        public Builder budget(BigDecimal value) {
            this.budget = value;
            return this;
        }

        /** Same as {@link #budget(BigDecimal)}. */
        public Builder budget(double value) {
            this.budget = BigDecimal.valueOf(value);
            return this;
        }

        public Builder currency(String value) {
            this.currency = value;
            return this;
        }

        /** 1 to 30, default 2. */
        public Builder travellers(int value) {
            this.travellers = value;
            return this;
        }

        public Builder children(int value) {
            this.children = value;
            return this;
        }

        public Builder childAges(List<Integer> values) {
            this.childAges = values;
            return this;
        }

        /** Same as {@link #childAges(List)}. */
        public Builder childAges(Integer... values) {
            this.childAges = List.of(values);
            return this;
        }

        /** 0 to 8; 0 lets the planner split the group. */
        public Builder rooms(int value) {
            this.rooms = value;
            return this;
        }

        /** 1 to 30, default 3. */
        public Builder nights(int value) {
            this.nights = value;
            return this;
        }

        /** any, this_month, next_month, in_2_3_months, within_6_months or within_12_months. */
        public Builder when(String value) {
            this.when = value;
            return this;
        }

        /** 0, 3, 4 or 5. */
        public Builder minStars(int value) {
            this.minStars = value;
            return this;
        }

        public Builder flexNights(boolean value) {
            this.flexNights = value;
            return this;
        }

        /** any, breakfast, half_board or all_inclusive. */
        public Builder board(String value) {
            this.board = value;
            return this;
        }

        public Builder refundableOnly(boolean value) {
            this.refundableOnly = value;
            return this;
        }

        /** Words such as beach, ski, party, spa, adults_only. */
        public Builder vibes(List<String> values) {
            this.vibes = values;
            return this;
        }

        /** Same as {@link #vibes(List)}. */
        public Builder vibes(String... values) {
            this.vibes = List.of(values);
            return this;
        }

        /** At most 5 places. */
        public Builder destinations(List<String> values) {
            this.destinations = values;
            return this;
        }

        /** Same as {@link #destinations(List)}. */
        public Builder destinations(String... values) {
            this.destinations = List.of(values);
            return this;
        }

        public Builder nearLat(double value) {
            this.nearLat = value;
            return this;
        }

        public Builder nearLng(double value) {
            this.nearLng = value;
            return this;
        }

        public Builder radiusKm(int value) {
            this.radiusKm = value;
            return this;
        }

        public Builder nearLabel(String value) {
            this.nearLabel = value;
            return this;
        }

        public Builder freeText(String value) {
            this.freeText = value;
            return this;
        }

        /** Returns the arguments. */
        public PlanTripsArgs build() {
            return new PlanTripsArgs(budget, currency, travellers, children, childAges, rooms, nights, when, minStars, flexNights, board, refundableOnly, vibes, destinations, nearLat, nearLng, radiusKm, nearLabel, freeText);
        }
    }
}

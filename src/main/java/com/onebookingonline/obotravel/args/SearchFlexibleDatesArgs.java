package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

/**
 * Arguments of {@code search_flexible_dates} (live). {@code earliest_check_in} and {@code latest_check_out} are required, with a hotel or a destination.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SearchFlexibleDatesArgs(
        @JsonProperty("earliest_check_in") String earliestCheckIn,
        @JsonProperty("latest_check_out") String latestCheckOut,
        @JsonProperty("hotel_id") String hotelId,
        @JsonProperty("hotel_token") String hotelToken,
        @JsonProperty("destination") String destination,
        @JsonProperty("destination_id") String destinationId,
        @JsonProperty("nights") Integer nights,
        @JsonProperty("currency") String currency,
        @JsonProperty("max_total_price") BigDecimal maxTotalPrice,
        @JsonProperty("weekends_only") Boolean weekendsOnly,
        @JsonProperty("min_stars") Integer minStars,
        @JsonProperty("guest_rating_min") Double guestRatingMin,
        @JsonProperty("adults") Integer adults,
        @JsonProperty("children") Integer children,
        @JsonProperty("children_ages") List<Integer> childrenAges,
        @JsonProperty("rooms") Rooms rooms) {

    /** Copies the lists, so the arguments cannot change after they are built. */
    public SearchFlexibleDatesArgs {
        childrenAges = childrenAges == null ? null : List.copyOf(childrenAges);
    }

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link SearchFlexibleDatesArgs}. Every setter is optional. */
    public static final class Builder {
        private String earliestCheckIn;
        private String latestCheckOut;
        private String hotelId;
        private String hotelToken;
        private String destination;
        private String destinationId;
        private Integer nights;
        private String currency;
        private BigDecimal maxTotalPrice;
        private Boolean weekendsOnly;
        private Integer minStars;
        private Double guestRatingMin;
        private Integer adults;
        private Integer children;
        private List<Integer> childrenAges;
        private Rooms rooms;

        private Builder() {
        }

        public Builder earliestCheckIn(String value) {
            this.earliestCheckIn = value;
            return this;
        }

        public Builder latestCheckOut(String value) {
            this.latestCheckOut = value;
            return this;
        }

        public Builder hotelId(String value) {
            this.hotelId = value;
            return this;
        }

        /** The older name of {@code hotel_id}. */
        public Builder hotelToken(String value) {
            this.hotelToken = value;
            return this;
        }

        public Builder destination(String value) {
            this.destination = value;
            return this;
        }

        public Builder destinationId(String value) {
            this.destinationId = value;
            return this;
        }

        /** 1 to 14, default 2. */
        public Builder nights(int value) {
            this.nights = value;
            return this;
        }

        public Builder currency(String value) {
            this.currency = value;
            return this;
        }

        public Builder maxTotalPrice(BigDecimal value) {
            this.maxTotalPrice = value;
            return this;
        }

        /** Same as {@link #maxTotalPrice(BigDecimal)}. */
        public Builder maxTotalPrice(double value) {
            this.maxTotalPrice = BigDecimal.valueOf(value);
            return this;
        }

        public Builder weekendsOnly(boolean value) {
            this.weekendsOnly = value;
            return this;
        }

        public Builder minStars(int value) {
            this.minStars = value;
            return this;
        }

        public Builder guestRatingMin(double value) {
            this.guestRatingMin = value;
            return this;
        }

        /** Adults per room, 1 to 8 (the server default is 2). */
        public Builder adults(int value) {
            this.adults = value;
            return this;
        }

        /** Children per room, 0 to 4. */
        public Builder children(int value) {
            this.children = value;
            return this;
        }

        /** The age of each child, 0 to 17. */
        public Builder childrenAges(List<Integer> values) {
            this.childrenAges = values;
            return this;
        }

        /** Same as {@link #childrenAges(List)}. */
        public Builder childrenAges(Integer... values) {
            this.childrenAges = List.of(values);
            return this;
        }

        /** A number of rooms (1 to 8) or the occupancy of each room. */
        public Builder rooms(Rooms value) {
            this.rooms = value;
            return this;
        }

        /** A number of rooms, each with the same occupancy. */
        public Builder rooms(int count) {
            this.rooms = Rooms.count(count);
            return this;
        }

        /** The occupancy of each room. */
        public Builder rooms(RoomSpec... rooms) {
            this.rooms = Rooms.of(rooms);
            return this;
        }

        /** Returns the arguments. */
        public SearchFlexibleDatesArgs build() {
            return new SearchFlexibleDatesArgs(earliestCheckIn, latestCheckOut, hotelId, hotelToken, destination, destinationId, nights, currency, maxTotalPrice, weekendsOnly, minStars, guestRatingMin, adults, children, childrenAges, rooms);
        }
    }
}

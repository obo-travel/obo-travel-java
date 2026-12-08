package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Arguments of {@code get_hotel_offers} (live). {@code hotel_id}, {@code check_in} and {@code check_out} are required.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GetHotelOffersArgs(
        @JsonProperty("hotel_id") String hotelId,
        @JsonProperty("check_in") String checkIn,
        @JsonProperty("check_out") String checkOut,
        @JsonProperty("currency") String currency,
        @JsonProperty("refundable_only") Boolean refundableOnly,
        @JsonProperty("meal_plan") String mealPlan,
        @JsonProperty("adults") Integer adults,
        @JsonProperty("children") Integer children,
        @JsonProperty("children_ages") List<Integer> childrenAges,
        @JsonProperty("rooms") Rooms rooms) {

    /** Copies the lists, so the arguments cannot change after they are built. */
    public GetHotelOffersArgs {
        childrenAges = childrenAges == null ? null : List.copyOf(childrenAges);
    }

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link GetHotelOffersArgs}. Every setter is optional. */
    public static final class Builder {
        private String hotelId;
        private String checkIn;
        private String checkOut;
        private String currency;
        private Boolean refundableOnly;
        private String mealPlan;
        private Integer adults;
        private Integer children;
        private List<Integer> childrenAges;
        private Rooms rooms;

        private Builder() {
        }

        public Builder hotelId(String value) {
            this.hotelId = value;
            return this;
        }

        public Builder checkIn(String value) {
            this.checkIn = value;
            return this;
        }

        public Builder checkOut(String value) {
            this.checkOut = value;
            return this;
        }

        public Builder currency(String value) {
            this.currency = value;
            return this;
        }

        public Builder refundableOnly(boolean value) {
            this.refundableOnly = value;
            return this;
        }

        public Builder mealPlan(String value) {
            this.mealPlan = value;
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
        public GetHotelOffersArgs build() {
            return new GetHotelOffersArgs(hotelId, checkIn, checkOut, currency, refundableOnly, mealPlan, adults, children, childrenAges, rooms);
        }
    }
}

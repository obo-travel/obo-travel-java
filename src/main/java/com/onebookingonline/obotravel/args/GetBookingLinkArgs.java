package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Arguments of {@code get_booking_link}. Give an offer, a hotel or a destination with dates.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record GetBookingLinkArgs(
        @JsonProperty("offer_id") String offerId,
        @JsonProperty("hotel_id") String hotelId,
        @JsonProperty("hotel_token") String hotelToken,
        @JsonProperty("destination") String destination,
        @JsonProperty("destination_id") String destinationId,
        @JsonProperty("check_in") String checkIn,
        @JsonProperty("check_out") String checkOut,
        @JsonProperty("currency") String currency,
        @JsonProperty("source_context") String sourceContext,
        @JsonProperty("adults") Integer adults,
        @JsonProperty("children") Integer children,
        @JsonProperty("children_ages") List<Integer> childrenAges,
        @JsonProperty("rooms") Rooms rooms) {

    /** Copies the lists, so the arguments cannot change after they are built. */
    public GetBookingLinkArgs {
        childrenAges = childrenAges == null ? null : List.copyOf(childrenAges);
    }

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link GetBookingLinkArgs}. Every setter is optional. */
    public static final class Builder {
        private String offerId;
        private String hotelId;
        private String hotelToken;
        private String destination;
        private String destinationId;
        private String checkIn;
        private String checkOut;
        private String currency;
        private String sourceContext;
        private Integer adults;
        private Integer children;
        private List<Integer> childrenAges;
        private Rooms rooms;

        private Builder() {
        }

        public Builder offerId(String value) {
            this.offerId = value;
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

        /** At most 40 characters of a to z, 0 to 9, {@code _}, {@code .} and {@code -}. Null sends the client's default; an empty string sends none. */
        public Builder sourceContext(String value) {
            this.sourceContext = value;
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
        public GetBookingLinkArgs build() {
            return new GetBookingLinkArgs(offerId, hotelId, hotelToken, destination, destinationId, checkIn, checkOut, currency, sourceContext, adults, children, childrenAges, rooms);
        }
    }
}

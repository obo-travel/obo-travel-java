package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Arguments of {@code find_deals} (live). {@code destination} is required.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record FindDealsArgs(
        @JsonProperty("destination") String destination,
        @JsonProperty("nights") Integer nights,
        @JsonProperty("currency") String currency,
        @JsonProperty("adults") Integer adults,
        @JsonProperty("children") Integer children,
        @JsonProperty("children_ages") List<Integer> childrenAges,
        @JsonProperty("rooms") Rooms rooms) {

    /** Copies the lists, so the arguments cannot change after they are built. */
    public FindDealsArgs {
        childrenAges = childrenAges == null ? null : List.copyOf(childrenAges);
    }

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link FindDealsArgs}. Every setter is optional. */
    public static final class Builder {
        private String destination;
        private Integer nights;
        private String currency;
        private Integer adults;
        private Integer children;
        private List<Integer> childrenAges;
        private Rooms rooms;

        private Builder() {
        }

        public Builder destination(String value) {
            this.destination = value;
            return this;
        }

        /** 1 to 7, default 2. */
        public Builder nights(int value) {
            this.nights = value;
            return this;
        }

        public Builder currency(String value) {
            this.currency = value;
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
        public FindDealsArgs build() {
            return new FindDealsArgs(destination, nights, currency, adults, children, childrenAges, rooms);
        }
    }
}

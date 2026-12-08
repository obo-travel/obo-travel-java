package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;

/**
 * Arguments of {@code search_hotels} (live). {@code check_in} and {@code check_out} are required.
 *
 * <p>Build it with {@link #builder()}. A null component is left out of the
 * request; an explicit {@code false} or {@code 0} is sent.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SearchHotelsArgs(
        @JsonProperty("check_in") String checkIn,
        @JsonProperty("check_out") String checkOut,
        @JsonProperty("destination") String destination,
        @JsonProperty("destination_id") String destinationId,
        @JsonProperty("latitude") Double latitude,
        @JsonProperty("longitude") Double longitude,
        @JsonProperty("max_distance_km") Double maxDistanceKm,
        @JsonProperty("min_stars") Integer minStars,
        @JsonProperty("star_ratings") List<Integer> starRatings,
        @JsonProperty("max_total_price") BigDecimal maxTotalPrice,
        @JsonProperty("min_total_price") BigDecimal minTotalPrice,
        @JsonProperty("guest_rating_min") Double guestRatingMin,
        @JsonProperty("meal_plan") String mealPlan,
        @JsonProperty("refundable_only") Boolean refundableOnly,
        @JsonProperty("hotel_name") String hotelName,
        @JsonProperty("brand") String brand,
        @JsonProperty("neighborhood") String neighborhood,
        @JsonProperty("amenities") List<String> amenities,
        @JsonProperty("currency") String currency,
        @JsonProperty("country") String country,
        @JsonProperty("sort") String sort,
        @JsonProperty("limit") Integer limit,
        @JsonProperty("offset") Integer offset,
        @JsonProperty("adults") Integer adults,
        @JsonProperty("children") Integer children,
        @JsonProperty("children_ages") List<Integer> childrenAges,
        @JsonProperty("rooms") Rooms rooms) {

    /** Copies the lists, so the arguments cannot change after they are built. */
    public SearchHotelsArgs {
        starRatings = starRatings == null ? null : List.copyOf(starRatings);
        amenities = amenities == null ? null : List.copyOf(amenities);
        childrenAges = childrenAges == null ? null : List.copyOf(childrenAges);
    }

    /** Returns an empty builder. */
    public static Builder builder() {
        return new Builder();
    }

    /** Builds a {@link SearchHotelsArgs}. Every setter is optional. */
    public static final class Builder {
        private String checkIn;
        private String checkOut;
        private String destination;
        private String destinationId;
        private Double latitude;
        private Double longitude;
        private Double maxDistanceKm;
        private Integer minStars;
        private List<Integer> starRatings;
        private BigDecimal maxTotalPrice;
        private BigDecimal minTotalPrice;
        private Double guestRatingMin;
        private String mealPlan;
        private Boolean refundableOnly;
        private String hotelName;
        private String brand;
        private String neighborhood;
        private List<String> amenities;
        private String currency;
        private String country;
        private String sort;
        private Integer limit;
        private Integer offset;
        private Integer adults;
        private Integer children;
        private List<Integer> childrenAges;
        private Rooms rooms;

        private Builder() {
        }

        /** Check-in date, YYYY-MM-DD. */
        public Builder checkIn(String value) {
            this.checkIn = value;
            return this;
        }

        /** Check-out date, YYYY-MM-DD, at most 30 nights after check-in. */
        public Builder checkOut(String value) {
            this.checkOut = value;
            return this;
        }

        /** A place name in any language. */
        public Builder destination(String value) {
            this.destination = value;
            return this;
        }

        /** A destination id from {@code search_destinations}. */
        public Builder destinationId(String value) {
            this.destinationId = value;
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

        public Builder maxDistanceKm(double value) {
            this.maxDistanceKm = value;
            return this;
        }

        /** 0 to 5. */
        public Builder minStars(int value) {
            this.minStars = value;
            return this;
        }

        /** Star counts, each 1 to 5. */
        public Builder starRatings(List<Integer> values) {
            this.starRatings = values;
            return this;
        }

        /** Same as {@link #starRatings(List)}. */
        public Builder starRatings(Integer... values) {
            this.starRatings = List.of(values);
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

        public Builder minTotalPrice(BigDecimal value) {
            this.minTotalPrice = value;
            return this;
        }

        /** Same as {@link #minTotalPrice(BigDecimal)}. */
        public Builder minTotalPrice(double value) {
            this.minTotalPrice = BigDecimal.valueOf(value);
            return this;
        }

        /** 0 to 10. */
        public Builder guestRatingMin(double value) {
            this.guestRatingMin = value;
            return this;
        }

        /** room_only, breakfast, half_board, full_board or all_inclusive. */
        public Builder mealPlan(String value) {
            this.mealPlan = value;
            return this;
        }

        public Builder refundableOnly(boolean value) {
            this.refundableOnly = value;
            return this;
        }

        public Builder hotelName(String value) {
            this.hotelName = value;
            return this;
        }

        public Builder brand(String value) {
            this.brand = value;
            return this;
        }

        public Builder neighborhood(String value) {
            this.neighborhood = value;
            return this;
        }

        public Builder amenities(List<String> values) {
            this.amenities = values;
            return this;
        }

        /** Same as {@link #amenities(List)}. */
        public Builder amenities(String... values) {
            this.amenities = List.of(values);
            return this;
        }

        /** ISO 4217, default USD. */
        public Builder currency(String value) {
            this.currency = value;
            return this;
        }

        public Builder country(String value) {
            this.country = value;
            return this;
        }

        public Builder sort(String value) {
            this.sort = value;
            return this;
        }

        /** 1 to 30, default 15. One page per call. */
        public Builder limit(int value) {
            this.limit = value;
            return this;
        }

        /** Pass {@code next_offset} of the previous page yourself. */
        public Builder offset(int value) {
            this.offset = value;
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
        public SearchHotelsArgs build() {
            return new SearchHotelsArgs(checkIn, checkOut, destination, destinationId, latitude, longitude, maxDistanceKm, minStars, starRatings, maxTotalPrice, minTotalPrice, guestRatingMin, mealPlan, refundableOnly, hotelName, brand, neighborhood, amenities, currency, country, sort, limit, offset, adults, children, childrenAges, rooms);
        }
    }
}

package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * One room in a list of rooms.
 *
 * @param adults adults in this room, 1 to 8
 * @param children the age of each child in this room, 0 to 17; null or empty for none
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record RoomSpec(
        @JsonProperty("adults") int adults,
        @JsonProperty("children") List<Integer> children) {

    /** Copies the list of ages. */
    public RoomSpec {
        children = children == null ? List.of() : List.copyOf(children);
    }

    /** A room for {@code adults} adults and children of the given ages. */
    public static RoomSpec of(int adults, int... childAges) {
        return new RoomSpec(adults, Arrays.stream(childAges).boxed().collect(Collectors.toList()));
    }
}

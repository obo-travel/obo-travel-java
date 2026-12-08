package com.onebookingonline.obotravel.args;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.List;
import java.util.Objects;

/**
 * The {@code rooms} argument: either a number of rooms, each with the
 * occupancy given by {@code adults} and {@code children}, or one
 * {@link RoomSpec} per room. Build it with {@link #count(int)} or
 * {@link #of(RoomSpec...)}.
 */
public final class Rooms {
    private final Integer count;
    private final List<RoomSpec> list;

    private Rooms(Integer count, List<RoomSpec> list) {
        this.count = count;
        this.list = list;
    }

    /** Asks for {@code count} rooms (1 to 8) with the same occupancy each. */
    public static Rooms count(int count) {
        return new Rooms(count, null);
    }

    /** Gives the occupancy of each room. */
    public static Rooms of(RoomSpec... rooms) {
        return new Rooms(null, List.of(rooms));
    }

    /** Gives the occupancy of each room. */
    public static Rooms of(List<RoomSpec> rooms) {
        return new Rooms(null, List.copyOf(rooms));
    }

    /** What is sent: an {@code Integer} or a {@code List<RoomSpec>}. */
    @JsonValue
    public Object value() {
        return list != null ? list : count;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Rooms r && Objects.equals(count, r.count) && Objects.equals(list, r.list);
    }

    @Override
    public int hashCode() {
        return Objects.hash(count, list);
    }

    @Override
    public String toString() {
        return "Rooms[" + value() + "]";
    }
}

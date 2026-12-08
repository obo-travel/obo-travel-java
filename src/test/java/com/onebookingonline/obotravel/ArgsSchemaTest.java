package com.onebookingonline.obotravel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.onebookingonline.obotravel.args.CompareHotelsArgs;
import com.onebookingonline.obotravel.args.FindCheapestWeekendsArgs;
import com.onebookingonline.obotravel.args.FindDealsArgs;
import com.onebookingonline.obotravel.args.GetBookingLinkArgs;
import com.onebookingonline.obotravel.args.GetHotelDetailsArgs;
import com.onebookingonline.obotravel.args.GetHotelOffersArgs;
import com.onebookingonline.obotravel.args.GetOfferPoliciesArgs;
import com.onebookingonline.obotravel.args.GetPriceCalendarArgs;
import com.onebookingonline.obotravel.args.GetTripIdeasArgs;
import com.onebookingonline.obotravel.args.ListBrandHotelsArgs;
import com.onebookingonline.obotravel.args.PlanTripsArgs;
import com.onebookingonline.obotravel.args.SearchDestinationsArgs;
import com.onebookingonline.obotravel.args.SearchFlexibleDatesArgs;
import com.onebookingonline.obotravel.args.SearchHotelsArgs;
import java.lang.reflect.RecordComponent;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

/** The argument names of every args type equal the property names in tools_list.json. */
class ArgsSchemaTest {
    private static final Map<String, Class<? extends Record>> ARGS = Map.ofEntries(
            Map.entry("search_destinations", SearchDestinationsArgs.class),
            Map.entry("search_hotels", SearchHotelsArgs.class),
            Map.entry("get_hotel_details", GetHotelDetailsArgs.class),
            Map.entry("get_hotel_offers", GetHotelOffersArgs.class),
            Map.entry("get_offer_policies", GetOfferPoliciesArgs.class),
            Map.entry("get_price_calendar", GetPriceCalendarArgs.class),
            Map.entry("find_deals", FindDealsArgs.class),
            Map.entry("plan_trips", PlanTripsArgs.class),
            Map.entry("get_trip_ideas", GetTripIdeasArgs.class),
            Map.entry("list_brand_hotels", ListBrandHotelsArgs.class),
            Map.entry("compare_hotels", CompareHotelsArgs.class),
            Map.entry("search_flexible_dates", SearchFlexibleDatesArgs.class),
            Map.entry("find_cheapest_weekends", FindCheapestWeekendsArgs.class),
            Map.entry("get_booking_link", GetBookingLinkArgs.class));

    private static Set<String> argumentNames(Class<? extends Record> type) {
        Set<String> names = new TreeSet<>();
        for (RecordComponent component : type.getRecordComponents()) {
            JsonProperty property = component.getAccessor().getAnnotation(JsonProperty.class);
            assertNotNull(property, type.getSimpleName() + "." + component.getName() + " has no @JsonProperty");
            names.add(property.value());
        }
        return names;
    }

    @Test
    void everyToolHasAnArgsTypeWithTheSchemaNames() {
        JsonNode tools = MockServer.fixtureJson("tools_list").path("tools");
        Set<String> listed = new TreeSet<>();
        for (JsonNode tool : tools) {
            String name = tool.path("name").asText();
            listed.add(name);
            Class<? extends Record> type = ARGS.get(name);
            assertNotNull(type, "no args type for " + name);
            Set<String> schema = new TreeSet<>();
            tool.path("inputSchema").path("properties").fieldNames().forEachRemaining(schema::add);
            assertEquals(schema, argumentNames(type), name);
        }
        assertEquals(new TreeSet<>(ARGS.keySet()), listed);
        assertEquals(14, listed.size());
    }

    @Test
    void theMockAnswersEveryTool() {
        assertEquals(new TreeSet<>(ARGS.keySet()), new TreeSet<>(MockServer.TOOL_NAMES));
        assertTrue(MockServer.TOOL_NAMES.stream().allMatch(n -> MockServer.fixtureJson(n).isObject()));
    }
}

package com.onebookingonline.obotravel;

import static com.onebookingonline.obotravel.TestSupport.assertJson;
import static com.onebookingonline.obotravel.TestSupport.assertOneRequest;
import static com.onebookingonline.obotravel.TestSupport.assertSameJson;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import com.onebookingonline.obotravel.args.RoomSpec;
import com.onebookingonline.obotravel.args.SearchDestinationsArgs;
import com.onebookingonline.obotravel.args.SearchFlexibleDatesArgs;
import com.onebookingonline.obotravel.args.SearchHotelsArgs;
import com.onebookingonline.obotravel.model.BookingLink;
import com.onebookingonline.obotravel.model.BrandHotels;
import com.onebookingonline.obotravel.model.Deals;
import com.onebookingonline.obotravel.model.DestinationSearch;
import com.onebookingonline.obotravel.model.FlexibleDates;
import com.onebookingonline.obotravel.model.HotelComparison;
import com.onebookingonline.obotravel.model.HotelDetails;
import com.onebookingonline.obotravel.model.HotelOffers;
import com.onebookingonline.obotravel.model.HotelSearch;
import com.onebookingonline.obotravel.model.OfferPolicies;
import com.onebookingonline.obotravel.model.PriceCalendar;
import com.onebookingonline.obotravel.model.RoomOffer;
import com.onebookingonline.obotravel.model.TripIdeas;
import com.onebookingonline.obotravel.model.TripPlan;
import com.onebookingonline.obotravel.model.Weekends;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClientTest {
    private static MockServer mock;
    private static OboTravelClient client;

    @BeforeAll
    static void startMock() {
        mock = MockServer.start();
        client = OboTravelClient.builder().baseUrl(mock.url()).build();
    }

    @AfterAll
    static void stopMock() {
        mock.close();
    }

    @BeforeEach
    void reset() {
        mock.reset();
    }

    private static BigDecimal dec(String v) {
        return new BigDecimal(v);
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, dec(expected).compareTo(actual), () -> "expected " + expected + " but got " + actual);
    }

    private static void assertToolCall(String tool) {
        assertOneRequest(mock);
        MockServer.Request request = mock.requests().get(0);
        assertEquals("/mcp", request.path());
        assertEquals("2.0", request.body().path("jsonrpc").asText());
        assertTrue(request.body().path("id").isIntegralNumber());
        assertEquals("tools/call", request.body().path("method").asText());
        assertEquals(tool, request.body().path("params").path("name").asText());
        assertEquals("application/json", request.headers().getFirst("Content-Type"));
        assertEquals("application/json", request.headers().getFirst("Accept"));
        assertEquals("obo-travel-java/0.1.0", request.headers().getFirst("User-Agent"));
    }

    // -----------------------------------------------------------------------
    // Every tool: request body and parsed fixture
    // -----------------------------------------------------------------------

    @Test
    void searchDestinations() {
        DestinationSearch r = client.searchDestinations(SearchDestinationsArgs.builder()
                .query("Lisbon").country("PT").latitude(0).longitude(-9.14).limit(5).build());
        assertToolCall("search_destinations");
        assertJson("{\"query\":\"Lisbon\",\"country\":\"PT\",\"latitude\":0,\"longitude\":-9.14,\"limit\":5}",
                mock.lastArguments());
        assertEquals("Lisbon", r.query());
        assertNull(r.translatedQuery());
        assertEquals(Boolean.FALSE, r.incomplete());
        assertEquals(2, r.candidates().size());
        assertEquals("d_example_lisbon", r.candidates().get(0).destinationId());
        assertEquals("city", r.candidates().get(0).type());
        assertEquals(List.of("Lisboa"), r.candidates().get(0).aliases());
        assertEquals(38.72, r.candidates().get(0).latitude());
        assertEquals(100, r.candidates().get(0).hotelCount());
        assertNull(r.candidates().get(0).hotelId());
        assertEquals("h_example_001", r.candidates().get(1).hotelId());
        assertAmount("4", r.candidates().get(1).stars());
        assertEquals(2, r.count());
        assertSameJson(MockServer.fixtureJson("search_destinations"), r.raw());
    }

    @Test
    void searchDestinationsWithoutQueryReadsTheDestinationsList() {
        mock.override("search_destinations", "{\"destinations\":[{\"destination_id\":\"d_x\",\"name\":\"Porto\"}],\"count\":1}");
        DestinationSearch r = client.searchDestinations(null);
        assertJson("{}", mock.lastArguments());
        assertEquals("Porto", r.candidates().get(0).name());
        assertFalse(r.raw().has("candidates"), "raw stays as the server sent it");
    }

    @Test
    void searchHotels() {
        HotelSearch r = client.searchHotels(SearchHotelsArgs.builder()
                .checkIn("2027-05-12").checkOut("2027-05-15").destination("Lisbon")
                .minStars(0).refundableOnly(false).offset(0).maxTotalPrice(500).guestRatingMin(8)
                .starRatings(4, 5).amenities("Pool").currency("EUR")
                .rooms(RoomSpec.of(2, 7), RoomSpec.of(1)).build());
        assertToolCall("search_hotels");
        assertJson("{\"check_in\":\"2027-05-12\",\"check_out\":\"2027-05-15\",\"destination\":\"Lisbon\","
                + "\"min_stars\":0,\"refundable_only\":false,\"offset\":0,\"max_total_price\":500,"
                + "\"guest_rating_min\":8,\"star_ratings\":[4,5],\"amenities\":[\"Pool\"],\"currency\":\"EUR\","
                + "\"rooms\":[{\"adults\":2,\"children\":[7]},{\"adults\":1}]}", mock.lastArguments());

        assertEquals(2, r.results().size());
        var first = r.results().get(0);
        assertEquals("h_example_001", first.hotelId());
        assertEquals("300 USD", first.price().text());
        assertEquals("100 USD", first.price().nightly().text());
        assertEquals(Boolean.TRUE, first.price().taxesIncluded());
        assertAmount("8.5", first.guestRating().score());
        assertEquals(100, first.guestRating().count());
        assertAmount("1.2", first.distanceKm());
        assertEquals("2027-05-09", first.freeCancellationUntil());
        assertEquals("value", first.recommendation().mode());
        assertEquals("live", first.freshness().source());
        assertTrue(first.bookingUrl().startsWith("https://"));
        var second = r.results().get(1);
        assertNull(second.guestRating());
        assertNull(second.distanceKm());
        assertNull(second.photoUrl());
        assertNull(second.recommendation());
        assertNull(second.freshness().quotedAt());
        assertNull(second.freshness().ageSeconds());
        assertEquals(2, r.total());
        assertEquals(0, r.offset());
        assertNull(r.nextOffset());
        assertEquals(3, r.nights());
        assertEquals(List.of(), r.unrecognizedArguments());
        assertSameJson(MockServer.fixtureJson("search_hotels"), r.raw());
    }

    @Test
    void getHotelDetails() {
        HotelDetails r = client.getHotelDetails(GetHotelDetailsArgs.builder().hotelId("h_example_001").build());
        assertToolCall("get_hotel_details");
        assertJson("{\"hotel_id\":\"h_example_001\"}", mock.lastArguments());
        assertEquals("Harbour View Hotel", r.hotel().name());
        assertEquals(38.7, r.hotel().coordinates().lat());
        assertEquals(List.of("Free WiFi", "Bar", "Air conditioning"), r.hotel().facilities());
        assertEquals(2, r.hotel().rooms().size());
        assertEquals("Family Room", r.hotel().rooms().get(1).name());
        assertNull(r.hotel().checkInTime());
        assertEquals(12, r.hotel().imageCount());
        assertNotNull(r.note());
        assertNotNull(r.raw());
    }

    @Test
    void getHotelOffers() {
        HotelOffers r = client.getHotelOffers(GetHotelOffersArgs.builder().hotelId("h_example_001")
                .checkIn("2027-05-12").checkOut("2027-05-15").adults(2).children(0).rooms(1)
                .refundableOnly(true).mealPlan("breakfast").build());
        assertToolCall("get_hotel_offers");
        assertJson("{\"hotel_id\":\"h_example_001\",\"check_in\":\"2027-05-12\",\"check_out\":\"2027-05-15\","
                + "\"adults\":2,\"children\":0,\"rooms\":1,\"refundable_only\":true,\"meal_plan\":\"breakfast\"}",
                mock.lastArguments());
        assertEquals("Harbour View Hotel", r.hotel().name());
        assertEquals(2, r.offers().size());
        RoomOffer a = r.offers().get(0);
        assertEquals("0123456789abcdef01234567", a.offerId());
        assertEquals("Double Room", a.room());
        assertEquals("12 EUR", a.price().extraCharges().get(0).amount().text());
        assertEquals("property", a.price().extraCharges().get(0).payableAt());
        assertEquals(Boolean.FALSE, a.price().taxesIncluded());
        assertEquals("free_cancellation", a.cancellation().kind());
        assertEquals("100 USD", a.cancellation().penalties().get(0).amount().text());
        assertEquals("reserve_now_pay_later", a.payment().timing());
        assertEquals("available", a.availability().status());
        assertNull(a.availability().roomsLeft());
        RoomOffer b = r.offers().get(1);
        assertNull(b.price().taxesIncluded());
        assertNull(b.freeCancellationUntil());
        assertEquals(Boolean.FALSE, b.refundable());
        assertEquals("limited", b.availability().status());
        assertEquals(2, b.availability().roomsLeft());
        assertNull(b.payment().chargeAt());
        assertEquals("300 USD", r.summary().cheapestTotal().text());
        assertEquals(Boolean.TRUE, r.available());
        assertEquals("2027-05-01T10:30:00Z", r.offerExpiresAt());
    }

    @Test
    void getOfferPolicies() {
        OfferPolicies r = client.getOfferPolicies(GetOfferPoliciesArgs.builder()
                .offerId("0123456789abcdef01234567").currency("USD").build());
        assertToolCall("get_offer_policies");
        assertJson("{\"offer_id\":\"0123456789abcdef01234567\",\"currency\":\"USD\"}", mock.lastArguments());
        assertAmount("300", r.confirmedPrice().totalPrice());
        assertEquals("300 USD", r.price().text());
        assertEquals(Boolean.FALSE, r.priceChangedSinceSearch());
        assertEquals(Boolean.TRUE, r.freeCancellation());
        assertEquals(2, r.penalties().size());
        assertEquals("percent", r.penalties().get(0).kind());
        assertEquals("150 USD", r.penalties().get(0).feeMoney().text());
        assertNull(r.penalties().get(1).feeUsd());
        assertAmount("3", r.penalties().get(1).feeNights());
        assertNull(r.penalties().get(1).to());
        assertEquals(List.of("Photo ID required at check in."), r.restrictions());
        assertEquals("pay_now", r.payment().timing());
        assertEquals(3, r.nights());
    }

    @Test
    void getPriceCalendar() {
        PriceCalendar r = client.getPriceCalendar(GetPriceCalendarArgs.builder().hotelId("h_example_001")
                .startDate("2027-05-01").endDate("2027-05-05").adults(2).build());
        assertToolCall("get_price_calendar");
        assertJson("{\"hotel_id\":\"h_example_001\",\"start_date\":\"2027-05-01\",\"end_date\":\"2027-05-05\",\"adults\":2}",
                mock.lastArguments());
        assertEquals(4, r.nights().size());
        assertAmount("110", r.nights().get("2027-05-02"));
        assertTrue(r.nights().containsKey("2027-05-04"));
        assertNull(r.nights().get("2027-05-04"));
        assertEquals("2027-05-03", r.cheapestNight().date());
        assertAmount("90", r.cheapestNight().amount());
        assertEquals(3, r.nightsWithPrices());
        assertEquals(Boolean.FALSE, r.partial());
    }

    @Test
    void findDeals() {
        Deals r = client.findDeals(FindDealsArgs.builder().destination("Lisbon").nights(2)
                .adults(2).children(1).childrenAges(7).build());
        assertToolCall("find_deals");
        assertJson("{\"destination\":\"Lisbon\",\"nights\":2,\"adults\":2,\"children\":1,\"children_ages\":[7]}",
                mock.lastArguments());
        assertEquals(1, r.deals().size());
        assertEquals("Harbour View Hotel", r.deals().get(0).hotel());
        assertEquals("200 USD", r.deals().get(0).price().text());
        assertNull(r.deals().get(0).freeCancellationUntil());
        assertEquals(List.of("2027-05-12", "2027-05-19"), r.windowsChecked());
        assertEquals(List.of("2027-05-26"), r.windowsSkipped());
        assertEquals(2, r.nights());
    }

    @Test
    void planTrips() {
        TripPlan r = client.planTrips(PlanTripsArgs.builder().budget(1000).nights(3).travellers(2)
                .minStars(0).rooms(0).flexNights(false).vibes("beach", "spa").destinations(List.of("Lisbon")).build());
        assertToolCall("plan_trips");
        assertJson("{\"budget\":1000,\"nights\":3,\"travellers\":2,\"min_stars\":0,\"rooms\":0,"
                + "\"flex_nights\":false,\"vibes\":[\"beach\",\"spa\"],\"destinations\":[\"Lisbon\"]}",
                mock.lastArguments());
        assertEquals(1000, r.budget().path("amount").asInt());
        assertEquals(1, r.offers().size());
        assertEquals("Example Garden Suites", r.offers().get(0).name());
        assertAmount("760", r.offers().get(0).leftover());
        assertEquals(Boolean.FALSE, r.offers().get(0).overBudget());
        assertNull(r.offers().get(0).photoUrl());
        assertTrue(r.plannerUrl().contains("travel-budget-planner"));
        assertAmount("240", r.minPriceFound());
        assertEquals(Boolean.FALSE, r.relaxed());
    }

    @Test
    void getTripIdeas() {
        TripIdeas r = client.getTripIdeas(GetTripIdeasArgs.builder().theme("city_break").build());
        assertToolCall("get_trip_ideas");
        assertJson("{\"theme\":\"city_break\"}", mock.lastArguments());
        assertEquals("city_break", r.theme());
        assertEquals("Lisbon", r.ideas().get(0).city());
        assertEquals(100, r.ideas().get(0).hotelsOnObo());
        assertEquals("d_example_lisbon", r.ideas().get(0).destinationId());
        assertEquals(List.of("city_break", "beach", "family"), r.availableThemes());
    }

    @Test
    void listBrandHotels() {
        BrandHotels r = client.listBrandHotels(ListBrandHotelsArgs.builder().brand("Example Collection")
                .country("PT").region("europe").build());
        assertToolCall("list_brand_hotels");
        assertJson("{\"brand\":\"Example Collection\",\"country\":\"PT\",\"region\":\"europe\"}", mock.lastArguments());
        assertEquals("example-collection", r.brand().slug());
        assertEquals(2, r.brand().hotelsOnObo());
        assertEquals(Boolean.FALSE, r.brand().hasWorldwidePage());
        assertNull(r.brand().worldwidePageUrl());
        assertEquals("80 USD", r.fromPrice().text());
        assertEquals("Europe", r.regions().get(0).label());
        assertEquals("PT", r.countries().get(0).code());
        assertTrue(r.countries().get(0).cities().isArray());
        assertEquals("80 USD", r.hotels().get(0).price().text());
    }

    @Test
    void compareHotels() {
        HotelComparison r = client.compareHotels(CompareHotelsArgs.builder()
                .hotelIds("h_example_001", "h_example_002").checkIn("2027-05-12").checkOut("2027-05-15")
                .latitude(38.7).longitude(-9.13).pointLabel("Old town").build());
        assertToolCall("compare_hotels");
        assertJson("{\"hotel_ids\":[\"h_example_001\",\"h_example_002\"],\"check_in\":\"2027-05-12\","
                + "\"check_out\":\"2027-05-15\",\"latitude\":38.7,\"longitude\":-9.13,\"point_label\":\"Old town\"}",
                mock.lastArguments());
        assertEquals(2, r.comparison().size());
        assertEquals("300 USD", r.comparison().get(0).total().text());
        assertNull(r.comparison().get(1).cheapestRefundableTotal());
        assertEquals("h_example_002", r.winners().get("cheapest"));
        assertEquals(List.of("Free WiFi"), r.sharedAmenities());
    }

    @Test
    void searchFlexibleDates() {
        FlexibleDates r = client.searchFlexibleDates(SearchFlexibleDatesArgs.builder()
                .earliestCheckIn("2027-05-01").latestCheckOut("2027-05-31").hotelId("h_example_001")
                .nights(3).weekendsOnly(false).build());
        assertToolCall("search_flexible_dates");
        assertJson("{\"earliest_check_in\":\"2027-05-01\",\"latest_check_out\":\"2027-05-31\","
                + "\"hotel_id\":\"h_example_001\",\"nights\":3,\"weekends_only\":false}", mock.lastArguments());
        assertEquals("hotel", r.mode());
        assertEquals("300 USD", r.results().get(0).price().text());
        assertAmount("30", r.results().get(0).savingsVsMedian());
        assertEquals("Harbour View Hotel", r.results().get(0).hotel().name());
        assertAmount("330", r.medianTotal());
    }

    @Test
    void findCheapestWeekends() {
        Weekends r = client.findCheapestWeekends(FindCheapestWeekendsArgs.builder()
                .destinationId("d_example_lisbon").weeks(8).build());
        assertToolCall("find_cheapest_weekends");
        assertJson("{\"destination_id\":\"d_example_lisbon\",\"weeks\":8}", mock.lastArguments());
        assertEquals("Lisbon", r.destination());
        assertEquals("Portugal", r.country());
        assertEquals(Boolean.TRUE, r.tracked());
        assertEquals(8, r.weeks());
        assertEquals(2, r.weekends().size());
        assertEquals("180 USD", r.weekends().get(0).price().text());
        assertAmount("20", r.weekends().get(0).savingPct());
        assertEquals("Fri 14 May to Sun 16 May", r.weekends().get(0).label());
        assertNotNull(r.note());
    }

    @Test
    void getBookingLink() {
        BookingLink r = client.getBookingLink(GetBookingLinkArgs.builder().hotelId("h_example_001")
                .checkIn("2027-05-12").checkOut("2027-05-15").adults(2).build());
        assertToolCall("get_booking_link");
        assertJson("{\"hotel_id\":\"h_example_001\",\"check_in\":\"2027-05-12\",\"check_out\":\"2027-05-15\","
                + "\"adults\":2,\"source_context\":\"github-java\"}", mock.lastArguments());
        String expectedUrl = MockServer.fixtureJson("get_booking_link").path("url").asText();
        assertEquals(expectedUrl, r.url(), "the link is passed on exactly as received");
        assertEquals(Boolean.TRUE, r.revalidate());
        assertEquals("Double Room", r.link().roomName());
        assertEquals("0123456789abcdef01234567", r.offer().offerId());
        assertEquals("Harbour View Hotel", r.hotel().name());
        assertTrue(r.destination() == null || r.destination().isNull());
        assertEquals(2, r.stay().path("adults").asInt());
    }

    // -----------------------------------------------------------------------
    // Arguments: nulls left out, false and 0 kept
    // -----------------------------------------------------------------------

    @Test
    void nullsAreLeftOut() {
        client.searchHotels(SearchHotelsArgs.builder().checkIn("2027-05-12").checkOut("2027-05-15").build());
        assertJson("{\"check_in\":\"2027-05-12\",\"check_out\":\"2027-05-15\"}", mock.lastArguments());
    }

    @Test
    void falseAndZeroAreKept() {
        client.searchHotels(SearchHotelsArgs.builder().checkIn("2027-05-12").checkOut("2027-05-15")
                .refundableOnly(false).minStars(0).offset(0).latitude(0).longitude(0).children(0).build());
        assertJson("{\"check_in\":\"2027-05-12\",\"check_out\":\"2027-05-15\",\"refundable_only\":false,"
                + "\"min_stars\":0,\"offset\":0,\"latitude\":0,\"longitude\":0,\"children\":0}", mock.lastArguments());
    }

    @Test
    void callToolLeavesNullValuesOut() {
        Map<String, Object> args = new HashMap<>();
        args.put("query", "Lisbon");
        args.put("country", null);
        args.put("limit", 0);
        ToolResult r = client.callTool("search_destinations", args);
        assertOneRequest(mock);
        assertJson("{\"query\":\"Lisbon\",\"limit\":0}", mock.lastArguments());
        assertEquals("search_destinations", r.name());
        assertSameJson(MockServer.fixtureJson("search_destinations"), r.structured());
        assertEquals(MockServer.fixture("search_destinations"), r.text());
        assertEquals("corr_mock_0001", r.correlationId());
        assertEquals(Boolean.FALSE, r.raw().path("isError").booleanValue());
    }

    @Test
    void callToolWithNullArgumentsSendsAnEmptyObject() {
        client.callTool("get_trip_ideas", null);
        assertJson("{}", mock.lastArguments());
    }

    @Test
    void callToolReadsTheTextWhenStructuredContentIsMissing() {
        mock.omitStructured(true);
        ToolResult r = client.callTool("get_trip_ideas", Map.of());
        assertSameJson(MockServer.fixtureJson("get_trip_ideas"), r.structured());
        TripIdeas typed = client.getTripIdeas(null);
        assertEquals("Lisbon", typed.ideas().get(0).city());
    }

    // -----------------------------------------------------------------------
    // Results tolerate unknown, missing and mistyped fields
    // -----------------------------------------------------------------------

    @Test
    void unknownMissingAndMistypedFieldsDoNotFail() {
        mock.override("search_hotels", "{\"results\":[{\"hotel_id\":\"h1\",\"stars\":\"four\",\"price\":7,"
                + "\"brand_new_field\":{\"a\":1}}],\"total\":\"many\",\"nights\":{\"x\":1},"
                + "\"unrecognized_arguments\":\"oops\",\"something_new\":[1,2,3]}");
        HotelSearch r = client.searchHotels(SearchHotelsArgs.builder().checkIn("2027-05-12").checkOut("2027-05-15").build());
        assertEquals("h1", r.results().get(0).hotelId());
        assertNull(r.results().get(0).stars());
        assertNull(r.results().get(0).price());
        assertNull(r.total());
        assertNull(r.nights());
        assertNull(r.unrecognizedArguments());
        assertNull(r.freshness());
        assertEquals(3, r.raw().path("something_new").size(), "unknown fields stay readable in raw");
    }

    // -----------------------------------------------------------------------
    // Source context
    // -----------------------------------------------------------------------

    @Test
    void sourceContextDefault() {
        assertEquals("github-java", client.sourceContext());
        client.getBookingLink(GetBookingLinkArgs.builder().offerId("0123456789abcdef01234567").build());
        assertEquals("github-java", mock.lastArguments().path("source_context").asText());
    }

    @Test
    void sourceContextOverrideOnTheClient() {
        OboTravelClient own = OboTravelClient.builder().baseUrl(mock.url()).sourceContext("my-app.v2").build();
        own.getBookingLink(GetBookingLinkArgs.builder().offerId("0123456789abcdef01234567").build());
        assertEquals("my-app.v2", mock.lastArguments().path("source_context").asText());
    }

    @Test
    void sourceContextOverrideInTheCall() {
        client.getBookingLink(GetBookingLinkArgs.builder().offerId("0123456789abcdef01234567")
                .sourceContext("in_call").build());
        assertEquals("in_call", mock.lastArguments().path("source_context").asText());
    }

    @Test
    void sourceContextOff() {
        OboTravelClient off = OboTravelClient.builder().baseUrl(mock.url()).sourceContext(null).build();
        assertNull(off.sourceContext());
        off.getBookingLink(GetBookingLinkArgs.builder().offerId("0123456789abcdef01234567").build());
        assertFalse(mock.lastArguments().has("source_context"));

        mock.reset();
        OboTravelClient empty = OboTravelClient.builder().baseUrl(mock.url()).sourceContext("").build();
        empty.getBookingLink(GetBookingLinkArgs.builder().offerId("0123456789abcdef01234567").build());
        assertFalse(mock.lastArguments().has("source_context"));

        mock.reset();
        client.getBookingLink(GetBookingLinkArgs.builder().offerId("0123456789abcdef01234567").sourceContext("").build());
        assertFalse(mock.lastArguments().has("source_context"), "an empty string in the call sends none");
    }

    @Test
    void sourceContextIsOnlySentByGetBookingLink() {
        client.searchHotels(SearchHotelsArgs.builder().checkIn("2027-05-12").checkOut("2027-05-15").build());
        assertFalse(mock.lastArguments().has("source_context"));
    }

    // -----------------------------------------------------------------------
    // Protocol methods
    // -----------------------------------------------------------------------

    @Test
    void initialize() {
        InitializeResult r = client.initialize();
        assertOneRequest(mock);
        JsonNode body = mock.requests().get(0).body();
        assertEquals("initialize", body.path("method").asText());
        assertEquals("2025-06-18", body.path("params").path("protocolVersion").asText());
        assertEquals("obo-travel-java", body.path("params").path("clientInfo").path("name").asText());
        assertEquals("0.1.0", body.path("params").path("clientInfo").path("version").asText());
        assertEquals("2025-06-18", r.protocolVersion());
        assertEquals("obo-travel-mock", r.serverName());
        assertNotNull(r.instructions());

        mock.reset();
        assertEquals("2024-11-05", client.initialize("2024-11-05").protocolVersion());
    }

    @Test
    void ping() {
        client.ping();
        assertOneRequest(mock);
        assertEquals("ping", mock.requests().get(0).body().path("method").asText());
        assertFalse(mock.requests().get(0).body().has("params"));
    }

    @Test
    void listTools() {
        List<ServerTool> tools = client.listTools();
        assertOneRequest(mock);
        assertEquals(MockServer.TOOL_NAMES.size(), tools.size());
        assertEquals(MockServer.TOOL_NAMES.stream().sorted().toList(),
                tools.stream().map(ServerTool::name).sorted().toList());
        assertTrue(tools.get(0).inputSchema().has("properties"));
    }

    @Test
    void notificationGets202() {
        mock.setMode(MockServer.Mode.ACCEPTED);
        client.notify("notifications/initialized");
        assertOneRequest(mock);
        JsonNode body = mock.requests().get(0).body();
        assertFalse(body.has("id"), "a notification has no id");
        assertEquals("notifications/initialized", body.path("method").asText());
    }

    @Test
    void requestIdsGrow() {
        client.ping();
        client.ping();
        List<MockServer.Request> all = mock.requests();
        assertEquals(2, all.size());
        assertTrue(all.get(1).body().path("id").asLong() > all.get(0).body().path("id").asLong());
    }

    @Test
    void builderChecksItsSettings() {
        assertThrows(IllegalArgumentException.class, () -> OboTravelClient.builder().baseUrl("ftp://example.com/mcp").build());
        assertThrows(IllegalArgumentException.class, () -> OboTravelClient.builder().baseUrl("not a url").build());
        assertThrows(IllegalArgumentException.class, () -> OboTravelClient.builder().timeout(java.time.Duration.ZERO).build());
        assertThrows(IllegalArgumentException.class, () -> OboTravelClient.builder().timeout(java.time.Duration.ofSeconds(-1)).build());
        assertThrows(IllegalArgumentException.class, () -> OboTravelClient.builder().maxResponseBytes(0).build());
        OboTravelClient defaults = OboTravelClient.create();
        assertEquals("https://onebookingonline.com/mcp", defaults.baseUrl());
        assertFalse(defaults.hasApiKey());
    }
}

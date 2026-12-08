package com.onebookingonline.obotravel;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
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
import com.onebookingonline.obotravel.model.TripIdeas;
import com.onebookingonline.obotravel.model.TripPlan;
import com.onebookingonline.obotravel.model.Weekends;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A client for the OBO Travel public MCP server, a read only hotel search
 * service.
 *
 * <p>Every method sends exactly one HTTP request: nothing is sent twice,
 * nothing waits, nothing loops over dates or pages. Redirects are never
 * followed. A client is safe for use from several threads. It never shows
 * its key: {@link #toString()} says only whether one is set.
 *
 * <pre>{@code
 * OboTravelClient client = OboTravelClient.create();
 * DestinationSearch places = client.searchDestinations(
 *         SearchDestinationsArgs.builder().query("Lisbon").build());
 * }</pre>
 */
public final class OboTravelClient {
    /** The version of this client. */
    public static final String VERSION = "0.1.0";
    /** The public MCP endpoint. */
    public static final String DEFAULT_BASE_URL = "https://onebookingonline.com/mcp";
    /** What {@link #getBookingLink} sends as {@code source_context} unless told otherwise. */
    public static final String DEFAULT_SOURCE_CONTEXT = "github-java";
    /** The default time one call may take before the answer starts. */
    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);
    /** The largest answer the client reads by default: 8 MB. */
    public static final int DEFAULT_MAX_RESPONSE_BYTES = 8 * 1024 * 1024;
    /** The default User-Agent header. */
    public static final String DEFAULT_USER_AGENT = "obo-travel-java/" + VERSION;
    /** The MCP protocol versions the server speaks, newest first. */
    public static final List<String> PROTOCOL_VERSIONS = List.of("2025-06-18", "2025-03-26", "2024-11-05");

    private final URI baseUri;
    private final String apiKey;
    private final Duration timeout;
    private final String userAgent;
    private final String sourceContext;
    private final int maxResponseBytes;
    private final HttpClient http;
    private final AtomicLong nextId = new AtomicLong();

    private OboTravelClient(Builder b, URI baseUri) {
        this.baseUri = baseUri;
        this.apiKey = b.apiKey;
        this.timeout = b.timeout;
        this.userAgent = b.userAgent;
        this.sourceContext = b.sourceContext;
        this.maxResponseBytes = b.maxResponseBytes;
        this.http = b.httpClient != null
                ? b.httpClient
                : HttpClient.newBuilder()
                        .followRedirects(HttpClient.Redirect.NEVER)
                        .connectTimeout(b.timeout)
                        .build();
    }

    /** A client with every default: the public endpoint, no key. */
    public static OboTravelClient create() {
        return builder().build();
    }

    /** Returns a builder with every default. */
    public static Builder builder() {
        return new Builder();
    }

    /** The endpoint the client posts to. */
    public String baseUrl() {
        return baseUri.toString();
    }

    /** Whether a personal key was given. The key itself is never exposed. */
    public boolean hasApiKey() {
        return apiKey != null;
    }

    /** What {@link #getBookingLink} sends by default, or null for none. */
    public String sourceContext() {
        return sourceContext;
    }

    /** Describes the client without its key. */
    @Override
    public String toString() {
        return "OboTravelClient[baseUrl=" + baseUri + ", apiKey=" + (apiKey != null ? "set" : "none") + "]";
    }

    // -----------------------------------------------------------------------
    // Catalogue tools: they answer from data the site already holds
    // -----------------------------------------------------------------------

    /**
     * Finds places by name or point, each with a {@code destination_id}. A
     * landmark lookup can count as one live call.
     */
    public DestinationSearch searchDestinations(SearchDestinationsArgs args) {
        ToolResult result = callTool("search_destinations", toArguments(args));
        JsonNode structured = result.structured();
        if (!structured.has("candidates") && structured.path("destinations").isArray()) {
            // Without a query the server lists covered cities under "destinations".
            ObjectNode copy = structured.deepCopy();
            copy.set("candidates", structured.get("destinations"));
            return decode(copy, structured, DestinationSearch.class);
        }
        return decode(structured, structured, DestinationSearch.class);
    }

    /** Returns the static details of one hotel. */
    public HotelDetails getHotelDetails(GetHotelDetailsArgs args) {
        return call("get_hotel_details", args, HotelDetails.class);
    }

    /** Returns destination ideas for a theme. */
    public TripIdeas getTripIdeas(GetTripIdeasArgs args) {
        return call("get_trip_ideas", args, TripIdeas.class);
    }

    /** Returns the hotels of one brand with from prices. */
    public BrandHotels listBrandHotels(ListBrandHotelsArgs args) {
        return call("list_brand_hotels", args, BrandHotels.class);
    }

    /**
     * Returns the lowest priced upcoming weekends of a place. The totals are
     * indicative, from tracked prices: confirm them with {@link #searchHotels}.
     */
    public Weekends findCheapestWeekends(FindCheapestWeekendsArgs args) {
        return call("find_cheapest_weekends", args, Weekends.class);
    }

    /**
     * Returns a link to book on the website. Pass the URL on exactly as
     * received. When the arguments carry no {@code source_context}, the
     * client's own is sent (default {@code github-java}); an empty string
     * sends none.
     */
    public BookingLink getBookingLink(GetBookingLinkArgs args) {
        ObjectNode arguments = toArguments(args);
        JsonNode given = arguments.get("source_context");
        if (given == null) {
            if (sourceContext != null) {
                arguments.put("source_context", sourceContext);
            }
        } else if (given.isTextual() && given.asText().isEmpty()) {
            arguments.remove("source_context");
        }
        ToolResult result = callTool("get_booking_link", arguments);
        return decode(result.structured(), result.structured(), BookingLink.class);
    }

    // -----------------------------------------------------------------------
    // Live tools: each call runs a live price search and counts against the
    // live limits
    // -----------------------------------------------------------------------

    /**
     * A live hotel search. One page per call: for the next page, call it
     * again yourself with {@code offset} set to {@code nextOffset()}.
     */
    public HotelSearch searchHotels(SearchHotelsArgs args) {
        return call("search_hotels", args, HotelSearch.class);
    }

    /** Returns the live room offers of one hotel. Offer ids expire after about 30 minutes. */
    public HotelOffers getHotelOffers(GetHotelOffersArgs args) {
        return call("get_hotel_offers", args, HotelOffers.class);
    }

    /** Checks one offer live: confirmed price, cancellation and payment terms. */
    public OfferPolicies getOfferPolicies(GetOfferPoliciesArgs args) {
        return call("get_offer_policies", args, OfferPolicies.class);
    }

    /** Returns live nightly prices of one hotel. */
    public PriceCalendar getPriceCalendar(GetPriceCalendarArgs args) {
        return call("get_price_calendar", args, PriceCalendar.class);
    }

    /** Returns low priced short stays coming up in a place (live). */
    public Deals findDeals(FindDealsArgs args) {
        return call("find_deals", args, Deals.class);
    }

    /** Returns stays that fit a total budget (live). */
    public TripPlan planTrips(PlanTripsArgs args) {
        return call("plan_trips", args, TripPlan.class);
    }

    /** Compares 2 to 4 hotels for the same stay (live). */
    public HotelComparison compareHotels(CompareHotelsArgs args) {
        return call("compare_hotels", args, HotelComparison.class);
    }

    /** Returns the lowest priced dates inside a window (live). The server picks the windows. */
    public FlexibleDates searchFlexibleDates(SearchFlexibleDatesArgs args) {
        return call("search_flexible_dates", args, FlexibleDates.class);
    }

    // -----------------------------------------------------------------------
    // Generic and protocol methods
    // -----------------------------------------------------------------------

    /**
     * Calls any tool by name. Null values in {@code args} are left out; a
     * null map sends no arguments.
     *
     * @throws ToolException when the tool answers with an error
     * @throws TransportException on an HTTP, network, JSON or JSON-RPC failure
     */
    public ToolResult callTool(String name, Map<String, ?> args) {
        ObjectNode arguments = Json.MAPPER.createObjectNode();
        if (args != null) {
            for (Map.Entry<String, ?> entry : args.entrySet()) {
                if (entry.getKey() == null || entry.getValue() == null) {
                    continue;
                }
                try {
                    arguments.set(entry.getKey(), Json.MAPPER.valueToTree(entry.getValue()));
                } catch (IllegalArgumentException e) {
                    throw new TransportException(ErrorCodes.INVALID_ARGUMENTS,
                            "an argument could not be encoded as JSON; nothing was sent", 0, false);
                }
            }
        }
        return callTool(name, arguments);
    }

    /** Returns the server's own tool list, each with its input schema. */
    public List<ServerTool> listTools() {
        JsonNode result = rpc("tools/list", null).result();
        List<ServerTool> tools = new ArrayList<>();
        for (JsonNode tool : result.path("tools")) {
            String name = textOrNull(tool.get("name"));
            if (name == null) {
                continue;
            }
            tools.add(new ServerTool(name, textOrNull(tool.get("description")), tool.get("inputSchema"), tool));
        }
        return List.copyOf(tools);
    }

    /**
     * The optional MCP handshake, asking for the newest protocol version. The
     * server is stateless: tools work without it.
     */
    public InitializeResult initialize() {
        return initialize(PROTOCOL_VERSIONS.get(0));
    }

    /** The optional MCP handshake, asking for the given protocol version. */
    public InitializeResult initialize(String protocolVersion) {
        ObjectNode params = Json.MAPPER.createObjectNode();
        params.put("protocolVersion", protocolVersion);
        params.putObject("capabilities");
        params.putObject("clientInfo").put("name", "obo-travel-java").put("version", VERSION);
        JsonNode result = rpc("initialize", params).result();
        JsonNode info = result.path("serverInfo");
        return new InitializeResult(textOrNull(result.get("protocolVersion")), textOrNull(info.get("name")),
                textOrNull(info.get("version")), textOrNull(result.get("instructions")), result);
    }

    /** Checks that the server answers. It does not count against the limits. */
    public void ping() {
        rpc("ping", null);
    }

    /**
     * Sends a JSON-RPC notification (a message without an id), such as
     * {@code notifications/initialized}. The server answers 202 with no body.
     */
    public void notify(String method) {
        ObjectNode message = Json.MAPPER.createObjectNode();
        message.put("jsonrpc", "2.0");
        message.put("method", Objects.requireNonNull(method, "method"));
        post(message);
    }

    // -----------------------------------------------------------------------
    // Internals
    // -----------------------------------------------------------------------

    private record Answer(JsonNode payload, int status, HttpHeaders headers) {
    }

    private record Reply(JsonNode result, String retryAfter) {
    }

    private static ObjectNode toArguments(Object args) {
        if (args == null) {
            return Json.MAPPER.createObjectNode();
        }
        try {
            return Json.MAPPER.valueToTree(args);
        } catch (IllegalArgumentException e) {
            throw new TransportException(ErrorCodes.INVALID_ARGUMENTS,
                    "the arguments could not be encoded as JSON; nothing was sent", 0, false);
        }
    }

    private <T> T call(String tool, Object args, Class<T> type) {
        ToolResult result = callTool(tool, toArguments(args));
        return decode(result.structured(), result.structured(), type);
    }

    private static <T> T decode(JsonNode node, JsonNode raw, Class<T> type) {
        try {
            return Json.decode(node, raw, type);
        } catch (IOException | RuntimeException e) {
            throw new TransportException(ErrorCodes.INVALID_RESPONSE,
                    "the tool answer could not be read as " + type.getSimpleName()
                            + "; callTool returns it untyped", 200, false);
        }
    }

    private ToolResult callTool(String name, ObjectNode arguments) {
        ObjectNode params = Json.MAPPER.createObjectNode();
        params.put("name", Objects.requireNonNull(name, "name"));
        params.set("arguments", arguments);
        Reply reply = rpc("tools/call", params);
        JsonNode result = reply.result();

        List<String> texts = new ArrayList<>();
        for (JsonNode part : result.path("content")) {
            if ("text".equals(part.path("type").asText()) && part.path("text").isTextual()) {
                texts.add(part.get("text").asText());
            }
        }
        String text = String.join("\n", texts);
        JsonNode structured = result.get("structuredContent");
        if (structured == null || !structured.isObject()) {
            structured = parseObject(text);
        }
        String correlationId = textOrNull(result.path("_meta").get("correlation_id"));
        if (result.path("isError").asBoolean(false)) {
            throw Errors.toolError(structured.path("error"), correlationId, reply.retryAfter());
        }
        return new ToolResult(name, structured, text, correlationId, result);
    }

    private static JsonNode parseObject(String text) {
        String trimmed = text.strip();
        if (trimmed.startsWith("{")) {
            try {
                JsonNode node = Json.MAPPER.readTree(trimmed);
                if (node != null && node.isObject()) {
                    return node;
                }
            } catch (JsonProcessingException e) {
                // Plain text: there is no structured part.
            }
        }
        return Json.MAPPER.createObjectNode();
    }

    /** Sends a request and returns its result object. */
    private Reply rpc(String method, JsonNode params) {
        ObjectNode message = Json.MAPPER.createObjectNode();
        message.put("jsonrpc", "2.0");
        message.put("id", nextId.incrementAndGet());
        message.put("method", method);
        if (params != null) {
            message.set("params", params);
        }
        Answer answer = post(message);
        String retryAfter = answer.headers() == null ? null : answer.headers().firstValue("Retry-After").orElse(null);
        if (answer.payload() == null) {
            throw new TransportException(ErrorCodes.INVALID_RESPONSE,
                    "the server sent no answer to a request", answer.status(), false);
        }
        JsonNode error = answer.payload().get("error");
        if (error != null && error.isObject()) {
            throw Errors.rpcError(error, answer.status(), retryAfter);
        }
        JsonNode result = answer.payload().get("result");
        if (result == null || !result.isObject()) {
            throw new TransportException(ErrorCodes.INVALID_RESPONSE,
                    "the server answer has no result object", answer.status(), false);
        }
        return new Reply(result, retryAfter);
    }

    /** Sends one JSON-RPC message in one HTTP request and reads the answer. */
    private Answer post(ObjectNode message) {
        byte[] body;
        try {
            body = Json.MAPPER.writeValueAsBytes(message);
        } catch (JsonProcessingException e) {
            throw new TransportException(ErrorCodes.INVALID_ARGUMENTS,
                    "the request could not be encoded as JSON; nothing was sent", 0, false);
        }
        HttpRequest.Builder request = HttpRequest.newBuilder(baseUri)
                .timeout(timeout)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(body));
        if (userAgent != null && !userAgent.isEmpty()) {
            request.header("User-Agent", userAgent);
        }
        if (apiKey != null) {
            request.header("X-OBO-Key", apiKey);
        }

        // The whole call, from sending to the last byte of the body, is bounded
        // by the timeout: the body is collected by CappedBody, and the wait for
        // it is a timed wait that cancels the exchange when the time is up.
        CompletableFuture<HttpResponse<byte[]>> future =
                http.sendAsync(request.build(), info -> CappedBody.handle(info, maxResponseBytes));
        HttpResponse<byte[]> response;
        try {
            response = future.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new TransportException(ErrorCodes.TIMEOUT, "the request timed out", 0, true);
        } catch (InterruptedException e) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            throw new TransportException(ErrorCodes.INTERRUPTED, "the call was interrupted", 0, false);
        } catch (ExecutionException e) {
            throw failure(e.getCause());
        }

        int status = response.statusCode();
        HttpHeaders headers = response.headers();
        if (status >= 300 && status < 400) {
            throw new TransportException(ErrorCodes.REDIRECT, "the server answered with a redirect (HTTP "
                    + status + "); redirects are not followed", status, false);
        }
        if (status == 401) {
            throw new TransportException(ErrorCodes.INVALID_API_KEY,
                    "the server did not accept the API key (HTTP 401)", status, false);
        }
        byte[] data = response.body() == null ? new byte[0] : response.body();
        if (data.length > maxResponseBytes) {
            throw tooLarge(status);
        }

        String retryAfter = headers.firstValue("Retry-After").orElse(null);
        if (status < 200 || status >= 300) {
            throw Errors.httpError(status, data, retryAfter);
        }
        if (status == 202 || new String(data, StandardCharsets.UTF_8).isBlank()) {
            return new Answer(null, status, headers);
        }
        JsonNode payload;
        try {
            payload = Json.MAPPER.readTree(data);
        } catch (IOException e) {
            payload = null;
        }
        if (payload == null || !payload.isObject()) {
            throw new TransportException(ErrorCodes.INVALID_RESPONSE,
                    "the server answered with invalid JSON", status, false);
        }
        return new Answer(payload, status, headers);
    }

    private TransportException tooLarge(int status) {
        return new TransportException(ErrorCodes.RESPONSE_TOO_LARGE,
                "the server answer is larger than " + maxResponseBytes + " bytes", status, false);
    }

    /**
     * The message of the network layer is dropped on purpose: it can repeat
     * request details. Only the kind of failure is kept.
     */
    private TransportException failure(Throwable cause) {
        for (Throwable t = cause; t != null; t = t.getCause()) {
            if (t instanceof CappedBody.TooLarge tooLarge) {
                return tooLarge(tooLarge.status);
            }
        }
        if (cause instanceof IOException io) {
            return networkError(io);
        }
        return new TransportException(ErrorCodes.NETWORK_ERROR, "could not reach the server ("
                + (cause == null ? "unknown" : cause.getClass().getSimpleName()) + ")", 0, true);
    }

    private static TransportException networkError(IOException e) {
        if (e instanceof HttpTimeoutException) {
            return new TransportException(ErrorCodes.TIMEOUT, "the request timed out", 0, true);
        }
        return new TransportException(ErrorCodes.NETWORK_ERROR,
                "could not reach the server (" + e.getClass().getSimpleName() + ")", 0, true);
    }

    private static String textOrNull(JsonNode node) {
        return node != null && node.isTextual() ? node.asText() : null;
    }

    /** Builds an {@link OboTravelClient}. Every setting is optional. */
    public static final class Builder {
        private String baseUrl = DEFAULT_BASE_URL;
        private String apiKey;
        private Duration timeout = DEFAULT_TIMEOUT;
        private String userAgent = DEFAULT_USER_AGENT;
        private String sourceContext = DEFAULT_SOURCE_CONTEXT;
        private int maxResponseBytes = DEFAULT_MAX_RESPONSE_BYTES;
        private HttpClient httpClient;

        private Builder() {
        }

        /** The MCP endpoint. Default {@value OboTravelClient#DEFAULT_BASE_URL}. */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * The optional personal key, sent as the {@code X-OBO-Key} header.
         * Refused at {@link #build()} when the base URL is plain http to a
         * host other than localhost, 127.0.0.1 or ::1. Null or empty means
         * no key.
         */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey == null || apiKey.isEmpty() ? null : apiKey;
            return this;
        }

        /**
         * The time one call may take, from sending to the last byte of the
         * answer. Default 30 seconds; it must be positive. It is also the
         * connect timeout of the HttpClient this client builds.
         */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        /** The User-Agent header. Default {@code obo-travel-java/0.1.0}; null or empty sends none. */
        public Builder userAgent(String userAgent) {
            this.userAgent = userAgent;
            return this;
        }

        /**
         * What {@link OboTravelClient#getBookingLink} sends as
         * {@code source_context} when the call does not say. Default
         * {@code github-java}; null or empty switches it off.
         */
        public Builder sourceContext(String sourceContext) {
            this.sourceContext = sourceContext == null || sourceContext.isEmpty() ? null : sourceContext;
            return this;
        }

        /** The largest answer the client reads. Default 8 MB; it must be positive. */
        public Builder maxResponseBytes(int maxResponseBytes) {
            this.maxResponseBytes = maxResponseBytes;
            return this;
        }

        /**
         * The HttpClient to send with, mainly for tests. It must be built
         * with {@code HttpClient.Redirect.NEVER}. Its proxy, authenticator
         * and cookie handler apply to every call.
         */
        public Builder httpClient(HttpClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }

        /**
         * Returns the client.
         *
         * @throws IllegalArgumentException when a setting is invalid; the
         *     message never contains the key
         */
        public OboTravelClient build() {
            URI uri;
            try {
                uri = new URI(Objects.requireNonNull(baseUrl, "baseUrl"));
            } catch (URISyntaxException e) {
                throw new IllegalArgumentException("the base URL must be an http or https URL");
            }
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            if (!(scheme.equals("http") || scheme.equals("https")) || uri.getHost() == null) {
                throw new IllegalArgumentException("the base URL must be an http or https URL");
            }
            if (apiKey != null) {
                if (scheme.equals("http") && !isLoopback(uri.getHost())) {
                    throw new IllegalArgumentException("an API key needs an https base URL "
                            + "(plain http is allowed only for localhost, 127.0.0.1 and ::1)");
                }
                if (!apiKey.chars().allMatch(c -> c > 0x20 && c < 0x7f)) {
                    throw new IllegalArgumentException("the API key may hold only visible ASCII characters");
                }
            }
            if (timeout == null || timeout.isZero() || timeout.isNegative()) {
                throw new IllegalArgumentException("the timeout must be positive");
            }
            if (maxResponseBytes <= 0 || maxResponseBytes == Integer.MAX_VALUE) {
                throw new IllegalArgumentException("the response size cap must be positive and below 2 GB");
            }
            if (userAgent != null && !userAgent.chars().allMatch(c -> c >= 0x20 && c < 0x7f)) {
                throw new IllegalArgumentException("the User-Agent may hold only printable ASCII characters");
            }
            if (httpClient != null && httpClient.followRedirects() != HttpClient.Redirect.NEVER) {
                throw new IllegalArgumentException("the HttpClient must be built with HttpClient.Redirect.NEVER");
            }
            return new OboTravelClient(this, uri);
        }

        private static boolean isLoopback(String host) {
            String h = host.toLowerCase(Locale.ROOT);
            return h.equals("localhost") || h.equals("127.0.0.1") || h.equals("[::1]") || h.equals("::1");
        }
    }
}

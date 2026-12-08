package com.onebookingonline.obotravel;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * An in-repo mock of the OBO Travel MCP server, for the tests and the
 * Quickstart example. It listens on 127.0.0.1 on a free port and answers
 * from the invented fixtures in {@code src/test/resources/fixtures}. Every
 * request is recorded. It never contacts anything else.
 */
public final class MockServer implements AutoCloseable {

    /** How the server answers. */
    public enum Mode {
        /** Answers from the fixtures. */
        OK,
        /** tools/call gets a RATE_LIMITED tool error with Retry-After; other methods but ping get -32000. */
        RATE_LIMITED,
        /** tools/call gets a tool error of the code set with {@link #setError}. */
        TOOL_ERROR,
        /** HTTP 503 with a plain JSON body and Retry-After. */
        UNAVAILABLE,
        /** HTTP 401, as for a key the server does not accept. */
        UNAUTHORIZED,
        /** HTTP 200 with a body that is not JSON. */
        MALFORMED,
        /** HTTP 400 with JSON-RPC error -32700. */
        PARSE_ERROR,
        /** HTTP 302 to /elsewhere on the same server. */
        REDIRECT,
        /** HTTP 200 with a body over 8 MB and no Content-Length. */
        OVERSIZED,
        /** HTTP 202 with no body for every message, as for a notification. */
        ACCEPTED,
        /** HTTP 200, the start of a body, then nothing for five seconds. */
        STALLED
    }

    /** One recorded request. */
    public record Request(String path, Headers headers, JsonNode body) {
    }

    public static final List<String> TOOL_NAMES = List.of(
            "search_destinations", "search_hotels", "get_hotel_details", "get_hotel_offers",
            "get_offer_policies", "get_price_calendar", "find_deals", "plan_trips",
            "get_trip_ideas", "list_brand_hotels", "compare_hotels", "search_flexible_dates",
            "find_cheapest_weekends", "get_booking_link");

    private static final Set<String> RETRYABLE = Set.of("NO_AVAILABILITY", "UPSTREAM_TIMEOUT",
            "UPSTREAM_ERROR", "RATE_LIMITED", "OFFER_EXPIRED", "PRICE_CHANGED", "TOOL_BUDGET_EXCEEDED", "INTERNAL", "OFFER_NOT_AVAILABLE");

    static final ObjectMapper MAPPER = new ObjectMapper();

    private final HttpServer server;
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final List<Request> requests = new ArrayList<>();
    private final Map<String, String> overrides = new ConcurrentHashMap<>();
    private volatile Mode mode = Mode.OK;
    private volatile String errorCode = "INVALID_INPUT";
    private volatile ObjectNode errorDetails;
    private volatile boolean omitStructured;

    private MockServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", this::handle);
        server.setExecutor(executor);
        server.start();
    }

    /** Starts a mock in OK mode. */
    public static MockServer start() {
        try {
            return new MockServer();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The endpoint to give the client. */
    public String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/mcp";
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    /** Sets the code (null for none) and details of the TOOL_ERROR mode. */
    public void setError(String code, ObjectNode details) {
        this.errorCode = code;
        this.errorDetails = details;
    }

    /** Answers the tool with this JSON instead of its fixture. */
    public void override(String tool, String json) {
        overrides.put(tool, json);
    }

    /** Sends only the text content, without structuredContent. */
    public void omitStructured(boolean omit) {
        this.omitStructured = omit;
    }

    public synchronized List<Request> requests() {
        return List.copyOf(requests);
    }

    /** Clears the recorded requests and returns to OK mode. */
    public synchronized void reset() {
        requests.clear();
        overrides.clear();
        mode = Mode.OK;
        errorCode = "INVALID_INPUT";
        errorDetails = null;
        omitStructured = false;
    }

    /** The arguments of the last tools/call. */
    public JsonNode lastArguments() {
        List<Request> all = requests();
        return all.get(all.size() - 1).body().path("params").path("arguments");
    }

    @Override
    public void close() {
        server.stop(0);
        executor.shutdownNow();
    }

    /** The text of fixtures/NAME.json. */
    public static String fixture(String name) {
        try (InputStream in = MockServer.class.getResourceAsStream("/fixtures/" + name + ".json")) {
            if (in == null) {
                throw new IllegalArgumentException("no fixture " + name);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static JsonNode fixtureJson(String name) {
        try {
            return MAPPER.readTree(fixture(name));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // -----------------------------------------------------------------------

    private void handle(HttpExchange ex) throws IOException {
        try (ex) {
            byte[] raw = ex.getRequestBody().readAllBytes();
            JsonNode body;
            try {
                body = MAPPER.readTree(raw);
            } catch (IOException e) {
                body = null;
            }
            synchronized (this) {
                requests.add(new Request(ex.getRequestURI().getPath(), ex.getRequestHeaders(), body));
            }
            if (!"POST".equals(ex.getRequestMethod())) {
                ex.sendResponseHeaders(405, -1);
                return;
            }
            if (!"/mcp".equals(ex.getRequestURI().getPath())) {
                ex.sendResponseHeaders(404, -1);
                return;
            }
            Mode m = mode;
            switch (m) {
                case REDIRECT -> {
                    ex.getResponseHeaders().set("Location", "/elsewhere");
                    ex.sendResponseHeaders(302, -1);
                    return;
                }
                case UNAVAILABLE -> {
                    write(ex, 503, json("{\"error\":{\"code\":\"UNAVAILABLE\",\"message\":\"Down for maintenance.\"}}"),
                            Map.of("Retry-After", "90"));
                    return;
                }
                case UNAUTHORIZED -> {
                    write(ex, 401, json("{\"error\":{\"code\":\"INVALID_API_KEY\",\"message\":\"Unknown key.\"}}"), Map.of());
                    return;
                }
                case PARSE_ERROR -> {
                    write(ex, 400, rpcError(null, -32700, "Parse error", null), Map.of());
                    return;
                }
                case ACCEPTED -> {
                    ex.sendResponseHeaders(202, -1);
                    return;
                }
                default -> {
                }
            }
            if (body == null || !body.isObject()) {
                write(ex, 400, rpcError(null, -32700, "Parse error", null), Map.of());
                return;
            }
            String method = body.path("method").asText("");
            if (method.isEmpty()) {
                write(ex, 400, rpcError(null, -32600, "Invalid Request", null), Map.of());
                return;
            }
            JsonNode id = body.get("id");
            if (id == null) {
                ex.sendResponseHeaders(202, -1);
                return;
            }
            if (m == Mode.MALFORMED) {
                byte[] bad = "{this is not json".getBytes(StandardCharsets.UTF_8);
                ex.getResponseHeaders().set("Content-Type", "application/json");
                ex.sendResponseHeaders(200, bad.length);
                ex.getResponseBody().write(bad);
                return;
            }
            if (m == Mode.STALLED) {
                ex.getResponseHeaders().set("Content-Type", "application/json");
                ex.sendResponseHeaders(200, 0);
                OutputStream out = ex.getResponseBody();
                try {
                    out.write("{\"jsonrpc\":\"2.0\",".getBytes(StandardCharsets.US_ASCII));
                    out.flush();
                    Thread.sleep(5000);
                    out.close();
                } catch (IOException | InterruptedException e) {
                    // The client gave up at its timeout.
                }
                return;
            }
            if (m == Mode.OVERSIZED) {
                ex.getResponseHeaders().set("Content-Type", "application/json");
                ex.sendResponseHeaders(200, 0);
                byte[] chunk = " ".repeat(64 * 1024).getBytes(StandardCharsets.US_ASCII);
                OutputStream out = ex.getResponseBody();
                try {
                    for (int sent = 0; sent < 8 * 1024 * 1024 + 4096; sent += chunk.length) {
                        out.write(chunk);
                    }
                } catch (IOException e) {
                    // The client stopped reading at its cap.
                }
                return;
            }
            JsonNode params = body.path("params");
            if (m == Mode.RATE_LIMITED && !method.equals("tools/call") && !method.equals("ping")) {
                write(ex, 200, rpcError(id, -32000, "Rate limit reached.",
                        json("{\"code\":\"RATE_LIMITED\",\"retry_after_seconds\":42}")), Map.of());
                return;
            }
            switch (method) {
                case "initialize" -> {
                    String asked = params.path("protocolVersion").asText("");
                    if (!List.of("2025-06-18", "2025-03-26", "2024-11-05").contains(asked)) {
                        asked = "2025-06-18";
                    }
                    ObjectNode result = MAPPER.createObjectNode();
                    result.put("protocolVersion", asked);
                    result.putObject("capabilities").putObject("tools");
                    result.putObject("serverInfo").put("name", "obo-travel-mock").put("version", "0.0.0");
                    result.put("instructions", "Mock server for tests. Read only.");
                    write(ex, 200, rpcResult(id, result), Map.of());
                }
                case "ping" -> write(ex, 200, rpcResult(id, MAPPER.createObjectNode()), Map.of());
                case "tools/list" -> write(ex, 200, rpcResult(id, fixtureJson("tools_list")), Map.of());
                case "tools/call" -> toolsCall(ex, id, params, m);
                default -> write(ex, 200, rpcError(id, -32601, "Method not found", null), Map.of());
            }
        }
    }

    private void toolsCall(HttpExchange ex, JsonNode id, JsonNode params, Mode m) throws IOException {
        if (m == Mode.RATE_LIMITED) {
            toolError(ex, id, "RATE_LIMITED", (ObjectNode) json("{\"retry_after_seconds\":30}"),
                    Map.of("Retry-After", "30"));
            return;
        }
        if (m == Mode.TOOL_ERROR) {
            toolError(ex, id, errorCode, errorDetails, Map.of());
            return;
        }
        String name = params.path("name").asText("");
        if (!TOOL_NAMES.contains(name)) {
            toolError(ex, id, "INVALID_INPUT", (ObjectNode) json("{\"tool\":" + MAPPER.writeValueAsString(name) + "}"), Map.of());
            return;
        }
        String data = overrides.getOrDefault(name, fixture(name));
        ObjectNode result = MAPPER.createObjectNode();
        ArrayNode content = result.putArray("content");
        content.addObject().put("type", "text").put("text", data);
        if (!omitStructured) {
            result.set("structuredContent", json(data));
        }
        result.put("isError", false);
        result.putObject("_meta").put("correlation_id", "corr_mock_0001");
        write(ex, 200, rpcResult(id, result), Map.of());
    }

    private static void toolError(HttpExchange ex, JsonNode id, String code, ObjectNode details,
                                  Map<String, String> headers) throws IOException {
        ObjectNode error = MAPPER.createObjectNode();
        if (code != null) {
            error.put("code", code);
        }
        error.put("message", "Mock tool error " + code + ".");
        error.put("retryable", code != null && RETRYABLE.contains(code));
        error.put("suggested_action", "Mock suggested action.");
        error.set("details", details == null ? MAPPER.createObjectNode() : details);
        ObjectNode structured = MAPPER.createObjectNode();
        structured.set("error", error);
        ObjectNode result = MAPPER.createObjectNode();
        result.putArray("content").addObject().put("type", "text").put("text", structured.toString());
        result.set("structuredContent", structured);
        result.put("isError", true);
        result.putObject("_meta").put("correlation_id", "corr_mock_error");
        write(ex, 200, rpcResult(id, result), headers);
    }

    private static JsonNode rpcError(JsonNode id, int code, String message, JsonNode data) {
        ObjectNode payload = MAPPER.createObjectNode();
        payload.put("jsonrpc", "2.0");
        payload.set("id", id);
        ObjectNode error = payload.putObject("error");
        error.put("code", code);
        error.put("message", message);
        if (data != null) {
            error.set("data", data);
        }
        return payload;
    }

    private static JsonNode rpcResult(JsonNode id, JsonNode result) {
        ObjectNode payload = MAPPER.createObjectNode();
        payload.put("jsonrpc", "2.0");
        payload.set("id", id);
        payload.set("result", result);
        return payload;
    }

    private static void write(HttpExchange ex, int status, JsonNode payload, Map<String, String> headers)
            throws IOException {
        byte[] bytes = MAPPER.writeValueAsBytes(payload);
        ex.getResponseHeaders().set("Content-Type", "application/json");
        headers.forEach((k, v) -> ex.getResponseHeaders().set(k, v));
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
    }

    static JsonNode json(String text) {
        try {
            return MAPPER.readTree(text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}

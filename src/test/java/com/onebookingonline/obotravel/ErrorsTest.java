package com.onebookingonline.obotravel;

import static com.onebookingonline.obotravel.TestSupport.assertOneRequest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.onebookingonline.obotravel.args.GetHotelOffersArgs;
import com.onebookingonline.obotravel.args.SearchHotelsArgs;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ErrorsTest {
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

    private static SearchHotelsArgs search() {
        return SearchHotelsArgs.builder().checkIn("2027-05-12").checkOut("2027-05-15").destination("Lisbon").build();
    }

    // -----------------------------------------------------------------------
    // Tool errors
    // -----------------------------------------------------------------------

    @Test
    void everyDocumentedToolCode() {
        Set<String> codes = new TreeSet<>(ErrorCodes.NOT_RETRYABLE_TOOL_CODES);
        codes.addAll(ErrorCodes.RETRYABLE_TOOL_CODES);
        assertEquals(16, codes.size());
        for (String code : codes) {
            mock.reset();
            mock.setMode(MockServer.Mode.TOOL_ERROR);
            mock.setError(code, null);
            ToolException e = assertThrows(ToolException.class, () -> client.searchHotels(search()), code);
            assertOneRequest(mock);
            assertEquals(code, e.code());
            assertEquals(ErrorCodes.RETRYABLE_TOOL_CODES.contains(code), e.isRetryable(), code);
            assertEquals(ErrorCodes.isRetryable(code), e.isRetryable(), code);
            assertEquals("Mock tool error " + code + ".", e.serverMessage());
            assertTrue(e.getMessage().contains(code));
            assertEquals("Mock suggested action.", e.suggestedAction());
            assertEquals("corr_mock_error", e.correlationId());
            assertTrue(e.details().isObject());
            assertEquals(Optional.empty(), e.retryAfter());
            assertInstanceOf(OboTravelException.class, e);
        }
    }

    @Test
    void anUnknownCodeStillMaps() {
        mock.setMode(MockServer.Mode.TOOL_ERROR);
        ObjectNode details = MockServer.MAPPER.createObjectNode().put("hint", "new");
        mock.setError("SOMETHING_NEW", details);
        ToolException e = assertThrows(ToolException.class, () -> client.searchHotels(search()));
        assertEquals("SOMETHING_NEW", e.code());
        assertFalse(e.isRetryable(), "as the server says");
        assertEquals("new", e.details().path("hint").asText());
        assertFalse(ErrorCodes.isRetryable("SOMETHING_NEW"));
    }

    @Test
    void aToolErrorWithoutCode() {
        mock.setMode(MockServer.Mode.TOOL_ERROR);
        mock.setError(null, null);
        ToolException e = assertThrows(ToolException.class, () -> client.callTool("get_trip_ideas", Map.of()));
        assertEquals(ErrorCodes.UNKNOWN_ERROR, e.code());
    }

    @Test
    void retryableFlagFromTheServerWins() {
        ToolException e = Errors.toolError(MockServer.json(
                "{\"code\":\"INVALID_INPUT\",\"message\":\"m\",\"retryable\":true}"), null, null);
        assertTrue(e.isRetryable());
        ToolException noFlag = Errors.toolError(MockServer.json("{\"code\":\"UPSTREAM_ERROR\",\"message\":\"m\"}"), null, null);
        assertTrue(noFlag.isRetryable(), "without a flag it comes from the code");
    }

    @Test
    void rateLimitedTool() {
        mock.setMode(MockServer.Mode.RATE_LIMITED);
        ToolException e = assertThrows(ToolException.class, () -> client.getHotelOffers(GetHotelOffersArgs.builder()
                .hotelId("h_example_001").checkIn("2027-05-12").checkOut("2027-05-15").build()));
        assertOneRequest(mock);
        assertEquals(ErrorCodes.RATE_LIMITED, e.code());
        assertTrue(e.isRetryable());
        assertEquals(Optional.of(Duration.ofSeconds(30)), e.retryAfter());
        assertEquals(30, e.details().path("retry_after_seconds").asInt());
    }

    @Test
    void retryAfterFromTheHeaderWhenDetailsHaveNone() {
        ToolException e = Errors.toolError(MockServer.json("{\"code\":\"RATE_LIMITED\",\"message\":\"m\"}"), null, "12");
        assertEquals(Optional.of(Duration.ofSeconds(12)), e.retryAfter());
        ToolException date = Errors.toolError(MockServer.json("{\"code\":\"RATE_LIMITED\",\"message\":\"m\"}"),
                null, "Wed, 21 Oct 2026 07:28:00 GMT");
        assertEquals(Optional.empty(), date.retryAfter(), "an HTTP date is ignored");
    }

    // -----------------------------------------------------------------------
    // Transport errors
    // -----------------------------------------------------------------------

    @Test
    void rateLimitOnAnotherMethodIsMinus32000() {
        mock.setMode(MockServer.Mode.RATE_LIMITED);
        TransportException e = assertThrows(TransportException.class, () -> client.listTools());
        assertOneRequest(mock);
        assertEquals(ErrorCodes.RATE_LIMITED, e.code());
        assertEquals(OptionalInt.of(-32000), e.rpcCode());
        assertTrue(e.isRetryable());
        assertEquals(Optional.of(Duration.ofSeconds(42)), e.retryAfter());
        assertEquals(200, e.status());

        mock.reset();
        mock.setMode(MockServer.Mode.RATE_LIMITED);
        assertEquals(ErrorCodes.RATE_LIMITED,
                assertThrows(TransportException.class, () -> client.initialize()).code());
        mock.reset();
        mock.setMode(MockServer.Mode.RATE_LIMITED);
        client.ping();
    }

    @Test
    void unavailable503WithPlainJsonBody() {
        mock.setMode(MockServer.Mode.UNAVAILABLE);
        TransportException e = assertThrows(TransportException.class, () -> client.searchHotels(search()));
        assertOneRequest(mock);
        assertEquals(ErrorCodes.UNAVAILABLE, e.code());
        assertEquals(503, e.status());
        assertTrue(e.isRetryable());
        assertEquals(Optional.of(Duration.ofSeconds(90)), e.retryAfter());
        assertEquals(OptionalInt.empty(), e.rpcCode(), "a plain JSON body is not a JSON-RPC error");
    }

    @Test
    void unauthorized401() {
        mock.setMode(MockServer.Mode.UNAUTHORIZED);
        TransportException e = assertThrows(TransportException.class, () -> client.ping());
        assertOneRequest(mock);
        assertEquals(ErrorCodes.INVALID_API_KEY, e.code());
        assertEquals(401, e.status());
        assertFalse(e.isRetryable());
    }

    @Test
    void malformedJson() {
        mock.setMode(MockServer.Mode.MALFORMED);
        TransportException e = assertThrows(TransportException.class, () -> client.searchHotels(search()));
        assertOneRequest(mock);
        assertEquals(ErrorCodes.INVALID_RESPONSE, e.code());
        assertFalse(e.isRetryable());
    }

    @Test
    void parseError400() {
        mock.setMode(MockServer.Mode.PARSE_ERROR);
        TransportException e = assertThrows(TransportException.class, () -> client.searchHotels(search()));
        assertOneRequest(mock);
        assertEquals(ErrorCodes.RPC_ERROR, e.code());
        assertEquals(400, e.status());
        assertEquals(OptionalInt.of(-32700), e.rpcCode());
        assertFalse(e.isRetryable());
    }

    @Test
    void accepted202ForARequestIsInvalid() {
        mock.setMode(MockServer.Mode.ACCEPTED);
        TransportException e = assertThrows(TransportException.class, () -> client.ping());
        assertOneRequest(mock);
        assertEquals(ErrorCodes.INVALID_RESPONSE, e.code());
        assertEquals(202, e.status());
    }

    @Test
    void httpErrorMapping() {
        byte[] plain = "{\"error\":{\"code\":\"UNAVAILABLE\",\"message\":\"x\"}}".getBytes(StandardCharsets.UTF_8);
        assertEquals(ErrorCodes.UNAVAILABLE, Errors.httpError(503, plain, "5").code());
        assertEquals(Optional.of(Duration.ofSeconds(5)), Errors.httpError(503, plain, "5").retryAfter());

        byte[] rpc = "{\"jsonrpc\":\"2.0\",\"id\":1,\"error\":{\"code\":-32603,\"message\":\"Internal error\"}}"
                .getBytes(StandardCharsets.UTF_8);
        TransportException mapped = Errors.httpError(503, rpc, null);
        assertEquals(ErrorCodes.RPC_ERROR, mapped.code());
        assertEquals(OptionalInt.of(-32603), mapped.rpcCode());
        assertTrue(mapped.isRetryable());

        byte[] intCode = "{\"error\":{\"code\":-32600,\"message\":\"Invalid Request\"}}".getBytes(StandardCharsets.UTF_8);
        assertEquals(OptionalInt.of(-32600), Errors.httpError(400, intCode, null).rpcCode());

        TransportException tooMany = Errors.httpError(429, new byte[0], "7");
        assertEquals(ErrorCodes.RATE_LIMITED, tooMany.code());
        assertTrue(tooMany.isRetryable());
        assertEquals(Optional.of(Duration.ofSeconds(7)), tooMany.retryAfter());

        TransportException server = Errors.httpError(500, "oops".getBytes(StandardCharsets.UTF_8), null);
        assertEquals(ErrorCodes.HTTP_ERROR, server.code());
        assertTrue(server.isRetryable());
        TransportException client404 = Errors.httpError(404, new byte[0], null);
        assertEquals(ErrorCodes.HTTP_ERROR, client404.code());
        assertFalse(client404.isRetryable());
    }

    @Test
    void aStalledBodyEndsAtTheTimeout() {
        mock.setMode(MockServer.Mode.STALLED);
        OboTravelClient c = OboTravelClient.builder().baseUrl(mock.url()).timeout(java.time.Duration.ofMillis(700)).build();
        long start = System.nanoTime();
        TransportException e = assertThrows(TransportException.class, () -> c.ping());
        long millis = (System.nanoTime() - start) / 1_000_000;
        assertEquals(ErrorCodes.TIMEOUT, e.code());
        assertTrue(e.isRetryable());
        assertTrue(millis < 3000, "the call ended after " + millis + " ms");
        TestSupport.assertOneRequest(mock);
    }

    @Test
    void timeoutAndNetworkFailures() {
        TestSupport.FailingHttpClient timeout = new TestSupport.FailingHttpClient(new HttpTimeoutException("request timed out"));
        OboTravelClient a = OboTravelClient.builder().baseUrl("https://example.invalid/mcp").httpClient(timeout).build();
        TransportException e = assertThrows(TransportException.class, () -> a.ping());
        assertEquals(ErrorCodes.TIMEOUT, e.code());
        assertTrue(e.isRetryable());
        assertEquals(0, e.status());
        assertEquals(1, timeout.sends.get());

        TestSupport.FailingHttpClient down = new TestSupport.FailingHttpClient(new java.net.ConnectException("refused"));
        OboTravelClient b = OboTravelClient.builder().baseUrl("https://example.invalid/mcp").httpClient(down).build();
        TransportException n = assertThrows(TransportException.class, () -> b.ping());
        assertEquals(ErrorCodes.NETWORK_ERROR, n.code());
        assertTrue(n.isRetryable());
        assertNull(n.getCause());
        assertEquals(1, down.sends.get());
    }

    @Test
    void argumentsThatCannotBeEncodedSendNothing() {
        TransportException e = assertThrows(TransportException.class,
                () -> client.callTool("search_hotels", Map.of("check_in", new Object())));
        assertEquals(ErrorCodes.INVALID_ARGUMENTS, e.code());
        assertEquals(0, mock.requests().size());
    }
}

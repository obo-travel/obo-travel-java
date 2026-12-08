package com.onebookingonline.obotravel;

import static com.onebookingonline.obotravel.TestSupport.assertOneRequest;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.onebookingonline.obotravel.args.SearchHotelsArgs;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.http.HttpClient;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

class SecurityTest {
    /** An invented key, used only in these tests. */
    private static final String KEY = "fake-key-for-tests-only";

    private static MockServer mock;

    @BeforeAll
    static void startMock() {
        mock = MockServer.start();
    }

    @AfterAll
    static void stopMock() {
        mock.close();
    }

    @BeforeEach
    void reset() {
        mock.reset();
    }

    private static OboTravelClient keyed() {
        return OboTravelClient.builder().baseUrl(mock.url()).apiKey(KEY).build();
    }

    private static String everything(Throwable t) {
        StringWriter out = new StringWriter();
        t.printStackTrace(new PrintWriter(out));
        return t.getMessage() + "\n" + t + "\n" + out;
    }

    private static void assertNoKey(Throwable t) {
        String all = everything(t);
        assertFalse(all.contains(KEY), () -> "the key leaked into " + t.getClass().getSimpleName());
    }

    @Test
    void theKeyIsSentInTheHeader() {
        keyed().ping();
        assertOneRequest(mock);
        assertEquals(KEY, mock.requests().get(0).headers().getFirst("X-OBO-Key"));
    }

    @Test
    void noKeyNoHeader() {
        OboTravelClient.builder().baseUrl(mock.url()).build().ping();
        assertNull(mock.requests().get(0).headers().getFirst("X-OBO-Key"));
        OboTravelClient.builder().baseUrl(mock.url()).apiKey("").build().ping();
        assertNull(mock.requests().get(1).headers().getFirst("X-OBO-Key"));
    }

    @Test
    void theKeyIsRefusedOverRemotePlainHttp() {
        for (String url : List.of("http://example.com/mcp", "http://10.0.0.1/mcp", "http://localhost.example.com/mcp",
                "http://127.0.0.2/mcp")) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                    () -> OboTravelClient.builder().baseUrl(url).apiKey(KEY).build(), url);
            assertNoKey(e);
            assertTrue(e.getMessage().contains("https"));
        }
        for (String url : List.of("https://example.com/mcp", "http://localhost:8080/mcp", "http://127.0.0.1/mcp",
                "http://[::1]:8080/mcp", "http://LOCALHOST/mcp")) {
            assertDoesNotThrow(() -> OboTravelClient.builder().baseUrl(url).apiKey(KEY).build(), url);
        }
        assertDoesNotThrow(() -> OboTravelClient.builder().baseUrl("http://example.com/mcp").build(),
                "plain http without a key is the caller's choice");
    }

    @Test
    void aKeyWithControlCharactersIsRefusedWithoutShowingIt() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> OboTravelClient.builder().apiKey(KEY + "\r\nX: y").build());
        assertNoKey(e);
    }

    @Test
    void toStringNeverShowsTheKey() {
        OboTravelClient client = keyed();
        assertFalse(client.toString().contains(KEY));
        assertTrue(client.toString().contains("apiKey=set"));
        assertTrue(client.hasApiKey());
        assertTrue(OboTravelClient.builder().baseUrl(mock.url()).build().toString().contains("apiKey=none"));
    }

    @Test
    void noExceptionMessageContainsTheKey() {
        OboTravelClient client = keyed();
        SearchHotelsArgs args = SearchHotelsArgs.builder().checkIn("2027-05-12").checkOut("2027-05-15").build();
        for (MockServer.Mode mode : MockServer.Mode.values()) {
            if (mode == MockServer.Mode.OK) {
                continue;
            }
            mock.reset();
            mock.setMode(mode);
            Executable call = () -> client.searchHotels(args);
            OboTravelException e = assertThrows(OboTravelException.class, call, mode.name());
            assertNoKey(e);
            assertOneRequest(mock);
        }
    }

    @Test
    void aNetworkErrorThatRepeatsTheKeyIsReducedToAFixedText() {
        TestSupport.FailingHttpClient stub = new TestSupport.FailingHttpClient(
                new IOException("connection reset while sending X-OBO-Key: " + KEY));
        OboTravelClient client = OboTravelClient.builder().baseUrl("https://example.invalid/mcp")
                .apiKey(KEY).httpClient(stub).build();
        TransportException e = assertThrows(TransportException.class, client::ping);
        assertEquals(1, stub.sends.get());
        assertEquals(ErrorCodes.NETWORK_ERROR, e.code());
        assertTrue(e.isRetryable());
        assertNull(e.getCause(), "the network exception is dropped");
        assertEquals(0, e.getSuppressed().length);
        assertNoKey(e);
        assertEquals("could not reach the server (IOException)", e.getMessage());
    }

    @Test
    void redirectsAreNotFollowed() {
        mock.setMode(MockServer.Mode.REDIRECT);
        TransportException e = assertThrows(TransportException.class, () -> keyed().ping());
        assertEquals(ErrorCodes.REDIRECT, e.code());
        assertEquals(302, e.status());
        assertFalse(e.isRetryable());
        assertOneRequest(mock);
        assertTrue(mock.requests().stream().noneMatch(r -> r.path().equals("/elsewhere")),
                "the redirect target was never requested");
    }

    @Test
    void anHttpClientThatFollowsRedirectsIsRefused() {
        HttpClient follows = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
        assertThrows(IllegalArgumentException.class, () -> OboTravelClient.builder().httpClient(follows).build());
    }

    @Test
    void anOversizedStreamedAnswerIsCut() {
        mock.setMode(MockServer.Mode.OVERSIZED);
        TransportException e = assertThrows(TransportException.class, () -> keyed().ping());
        assertEquals(ErrorCodes.RESPONSE_TOO_LARGE, e.code());
        assertEquals(200, e.status());
        assertOneRequest(mock);
    }

    @Test
    void anAnswerOverASmallerCapIsRefused() {
        OboTravelClient small = OboTravelClient.builder().baseUrl(mock.url()).maxResponseBytes(256).build();
        TransportException e = assertThrows(TransportException.class, () -> small.callTool("search_hotels", null));
        assertEquals(ErrorCodes.RESPONSE_TOO_LARGE, e.code());
        assertOneRequest(mock);
        mock.reset();
        assertDoesNotThrow(small::ping, "a small answer under the cap is read");
    }
}

package com.onebookingonline.obotravel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Comparator;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;

final class TestSupport {
    private TestSupport() {
    }

    /** Compares JSON with numbers compared by value, so 300 equals 300.0. */
    private static final Comparator<JsonNode> NUMERIC = (a, b) -> {
        if (a.isNumber() && b.isNumber()) {
            return a.decimalValue().compareTo(b.decimalValue());
        }
        return a.equals(b) ? 0 : 1;
    };

    static void assertJson(String expected, JsonNode actual) {
        JsonNode want = MockServer.json(expected);
        assertTrue(want.equals(NUMERIC, actual), () -> "expected " + want + " but got " + actual);
    }

    /** Compares two JSON trees with numbers compared by value. */
    static void assertSameJson(JsonNode expected, JsonNode actual) {
        assertTrue(expected.equals(NUMERIC, actual), () -> "expected " + expected + " but got " + actual);
    }

    static void assertOneRequest(MockServer mock) {
        assertEquals(1, mock.requests().size(), "exactly one request per call");
    }

    /** An HttpClient that never sends anything and fails every send with the given exception. */
    static final class FailingHttpClient extends HttpClient {
        final AtomicInteger sends = new AtomicInteger();
        private final IOException toThrow;

        FailingHttpClient(IOException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public Optional<CookieHandler> cookieHandler() {
            return Optional.empty();
        }

        @Override
        public Optional<Duration> connectTimeout() {
            return Optional.empty();
        }

        @Override
        public Redirect followRedirects() {
            return Redirect.NEVER;
        }

        @Override
        public Optional<ProxySelector> proxy() {
            return Optional.empty();
        }

        @Override
        public SSLContext sslContext() {
            return null;
        }

        @Override
        public SSLParameters sslParameters() {
            return new SSLParameters();
        }

        @Override
        public Optional<Authenticator> authenticator() {
            return Optional.empty();
        }

        @Override
        public Version version() {
            return Version.HTTP_1_1;
        }

        @Override
        public Optional<Executor> executor() {
            return Optional.empty();
        }

        @Override
        public <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler)
                throws IOException {
            sends.incrementAndGet();
            throw toThrow;
        }

        @Override
        public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request,
                                                                HttpResponse.BodyHandler<T> handler) {
            sends.incrementAndGet();
            return CompletableFuture.failedFuture(toThrow);
        }

        @Override
        public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request,
                                                                HttpResponse.BodyHandler<T> handler,
                                                                HttpResponse.PushPromiseHandler<T> push) {
            throw new UnsupportedOperationException();
        }
    }
}

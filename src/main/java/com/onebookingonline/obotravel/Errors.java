package com.onebookingonline.obotravel;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.time.Duration;

/** Maps server answers to exceptions. */
final class Errors {
    private Errors() {
    }

    /** Builds a ToolException from {@code structuredContent.error}. A missing or unknown code still maps. */
    static ToolException toolError(JsonNode error, String correlationId, String retryAfterHeader) {
        String code = text(error.get("code"));
        if (code == null || code.isEmpty()) {
            code = ErrorCodes.UNKNOWN_ERROR;
        }
        String message = text(error.get("message"));
        if (message == null || message.isEmpty()) {
            message = "the tool returned an error";
        }
        JsonNode details = error.get("details");
        if (details == null || !details.isObject()) {
            details = Json.MAPPER.createObjectNode();
        }
        JsonNode flag = error.get("retryable");
        boolean retryable = flag != null && flag.isBoolean() ? flag.booleanValue() : ErrorCodes.isRetryable(code);
        Duration retryAfter = first(seconds(details.get("retry_after_seconds")), seconds(retryAfterHeader));
        return new ToolException(code, message, retryable, text(error.get("suggested_action")),
                details, correlationId, retryAfter);
    }

    /** Maps a JSON-RPC error object. */
    static TransportException rpcError(JsonNode error, int status, String retryAfterHeader) {
        JsonNode rawCode = error.get("code");
        Integer rpcCode = rawCode != null && rawCode.isIntegralNumber() && rawCode.canConvertToInt()
                ? rawCode.intValue() : null;
        String message = text(error.get("message"));
        if (message == null || message.isEmpty()) {
            message = "JSON-RPC error";
        }
        message = "JSON-RPC error" + (rpcCode != null ? " " + rpcCode : "") + ": " + message;
        JsonNode data = error.path("data");
        Duration retryAfter = first(seconds(data.get("retry_after_seconds")), seconds(retryAfterHeader));
        String code = text(data.get("code"));
        if (ErrorCodes.RATE_LIMITED.equals(code)) {
            return new TransportException(ErrorCodes.RATE_LIMITED, message, status, rpcCode, true, retryAfter);
        }
        if (code == null || code.isEmpty()) {
            code = ErrorCodes.RPC_ERROR;
        }
        return new TransportException(code, message, status, rpcCode, status >= 500, retryAfter);
    }

    /**
     * Maps a non 2xx answer. A body counts as a JSON-RPC error only when it
     * has a {@code jsonrpc} member or an integer error code; the plain JSON
     * body of a 503 does not.
     */
    static TransportException httpError(int status, byte[] body, String retryAfterHeader) {
        JsonNode payload = null;
        try {
            payload = Json.MAPPER.readTree(body);
        } catch (IOException e) {
            // Not JSON: mapped by status below.
        }
        if (payload != null && payload.isObject()) {
            JsonNode error = payload.get("error");
            if (error != null && error.isObject()
                    && (payload.has("jsonrpc") || error.path("code").isIntegralNumber())) {
                return rpcError(error, status, retryAfterHeader);
            }
        }
        Duration retryAfter = seconds(retryAfterHeader);
        if (status == 503) {
            return new TransportException(ErrorCodes.UNAVAILABLE, "the server is unavailable (HTTP 503)",
                    status, null, true, retryAfter);
        }
        if (status == 429) {
            return new TransportException(ErrorCodes.RATE_LIMITED, "too many requests (HTTP 429)",
                    status, null, true, retryAfter);
        }
        return new TransportException(ErrorCodes.HTTP_ERROR, "HTTP " + status + " from the server",
                status, null, status >= 500, retryAfter);
    }

    /** A whole number of seconds from a JSON number, or null. */
    static Duration seconds(JsonNode value) {
        if (value == null || !value.isNumber()) {
            return null;
        }
        double v = value.doubleValue();
        if (!(v >= 0) || v > 1e9) {
            return null;
        }
        return Duration.ofSeconds((long) Math.ceil(v));
    }

    /** A whole number of seconds from a Retry-After header, or null (an HTTP date is ignored). */
    static Duration seconds(String header) {
        if (header == null) {
            return null;
        }
        try {
            long v = Long.parseLong(header.strip());
            return v >= 0 && v <= 1_000_000_000L ? Duration.ofSeconds(v) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Duration first(Duration a, Duration b) {
        return a != null ? a : b;
    }

    private static String text(JsonNode node) {
        return node != null && node.isTextual() ? node.asText() : null;
    }
}

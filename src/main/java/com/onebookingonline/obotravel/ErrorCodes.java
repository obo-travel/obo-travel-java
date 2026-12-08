package com.onebookingonline.obotravel;

import java.util.Set;

/**
 * The error codes of this client. A code the server sends that is not listed
 * here still arrives, unchanged, in a {@link ToolException}.
 */
public final class ErrorCodes {
    private ErrorCodes() {
    }

    // Tool error codes the server documents. Not retryable:

    /** An argument is missing or invalid. */
    public static final String INVALID_INPUT = "INVALID_INPUT";
    /** The dates are invalid, in the past or too far apart. */
    public static final String INVALID_DATES = "INVALID_DATES";
    /** The adults, children or rooms are invalid. */
    public static final String INVALID_OCCUPANCY = "INVALID_OCCUPANCY";
    /** No place matches the destination. */
    public static final String DESTINATION_NOT_FOUND = "DESTINATION_NOT_FOUND";
    /** Several places match the destination: pick one by its id. */
    public static final String DESTINATION_AMBIGUOUS = "DESTINATION_AMBIGUOUS";
    /** The hotel id is unknown. */
    public static final String HOTEL_NOT_FOUND = "HOTEL_NOT_FOUND";
    /** The currency is not supported. */
    public static final String UNSUPPORTED_CURRENCY = "UNSUPPORTED_CURRENCY";

    // Retryable:

    /** Nothing is available for this stay right now. */
    public static final String NO_AVAILABILITY = "NO_AVAILABILITY";
    /** A price source did not answer in time. */
    public static final String UPSTREAM_TIMEOUT = "UPSTREAM_TIMEOUT";
    /** A price source failed. */
    public static final String UPSTREAM_ERROR = "UPSTREAM_ERROR";
    /** A limit was reached; see {@link OboTravelException#retryAfter()}. */
    public static final String RATE_LIMITED = "RATE_LIMITED";
    /** The offer id expired: fetch the offers again. */
    public static final String OFFER_EXPIRED = "OFFER_EXPIRED";
    /** The price changed since the search. */
    public static final String PRICE_CHANGED = "PRICE_CHANGED";
    /** The call needed more work than one call may do. */
    public static final String TOOL_BUDGET_EXCEEDED = "TOOL_BUDGET_EXCEEDED";
    /** The server failed. */
    public static final String INTERNAL = "INTERNAL";
    /** The offer cannot be booked any more: fetch the offers again. */
    public static final String OFFER_NOT_AVAILABLE = "OFFER_NOT_AVAILABLE";

    /** A tool error that carried no code at all. */
    public static final String UNKNOWN_ERROR = "UNKNOWN_ERROR";

    // Codes of a TransportException. RATE_LIMITED is used there too, for a
    // limit hit on a method other than tools/call.

    /** HTTP 401: the server did not accept the personal key. */
    public static final String INVALID_API_KEY = "INVALID_API_KEY";
    /** HTTP 503: the server is unavailable for now. */
    public static final String UNAVAILABLE = "UNAVAILABLE";
    /** The request timed out. */
    public static final String TIMEOUT = "TIMEOUT";
    /** The server could not be reached. */
    public static final String NETWORK_ERROR = "NETWORK_ERROR";
    /** The calling thread was interrupted. */
    public static final String INTERRUPTED = "INTERRUPTED";
    /** The server answered with a redirect, which is never followed. */
    public static final String REDIRECT = "REDIRECT";
    /** The answer is larger than the size cap. */
    public static final String RESPONSE_TOO_LARGE = "RESPONSE_TOO_LARGE";
    /** The answer is not valid JSON or not the expected JSON-RPC shape. */
    public static final String INVALID_RESPONSE = "INVALID_RESPONSE";
    /** Another HTTP status. */
    public static final String HTTP_ERROR = "HTTP_ERROR";
    /** A JSON-RPC error without a code of ours, such as -32700 or -32601. */
    public static final String RPC_ERROR = "RPC_ERROR";
    /** The arguments could not be sent; nothing was sent. */
    public static final String INVALID_ARGUMENTS = "INVALID_ARGUMENTS";

    /** The documented tool error codes that are not retryable. */
    public static final Set<String> NOT_RETRYABLE_TOOL_CODES = Set.of(
            INVALID_INPUT, INVALID_DATES, INVALID_OCCUPANCY, DESTINATION_NOT_FOUND,
            DESTINATION_AMBIGUOUS, HOTEL_NOT_FOUND, UNSUPPORTED_CURRENCY);

    /** The documented tool error codes that are retryable. */
    public static final Set<String> RETRYABLE_TOOL_CODES = Set.of(
            NO_AVAILABILITY, UPSTREAM_TIMEOUT, UPSTREAM_ERROR, RATE_LIMITED,
            OFFER_EXPIRED, PRICE_CHANGED, TOOL_BUDGET_EXCEEDED, INTERNAL, OFFER_NOT_AVAILABLE);

    /**
     * Whether a documented tool error code usually means a later call may
     * succeed. Unknown codes return false.
     */
    public static boolean isRetryable(String code) {
        return code != null && RETRYABLE_TOOL_CODES.contains(code);
    }
}

package com.onebookingonline.obotravel;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

/**
 * Every failure of a call. It is unchecked: catch {@link ToolException} or
 * {@link TransportException}, or this class for both.
 *
 * <p>Nothing in this client calls again by itself. When {@link #isRetryable()}
 * is true, you decide whether and when to call again; {@link #retryAfter()}
 * carries the wait the server asked for, when it sent one.
 */
public abstract sealed class OboTravelException extends RuntimeException
        permits ToolException, TransportException {
    private static final long serialVersionUID = 1L;

    private final String code;
    private final boolean retryable;
    private final Duration retryAfter;

    OboTravelException(String code, String message, boolean retryable, Duration retryAfter) {
        // No cause is ever attached: a cause from the network layer could
        // repeat request details, so only a fixed text and a code are kept.
        super(message, null, false, true);
        this.code = Objects.requireNonNull(code);
        this.retryable = retryable;
        this.retryAfter = retryAfter;
    }

    /** The error code, such as {@code RATE_LIMITED}. See {@link ErrorCodes}. */
    public String code() {
        return code;
    }

    /** Whether a later call may succeed. */
    public boolean isRetryable() {
        return retryable;
    }

    /** The wait the server asked for, when it sent one. */
    public Optional<Duration> retryAfter() {
        return Optional.ofNullable(retryAfter);
    }
}

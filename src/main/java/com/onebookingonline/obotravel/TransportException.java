package com.onebookingonline.obotravel;

import java.time.Duration;
import java.util.OptionalInt;

/**
 * An HTTP, network, JSON or JSON-RPC level failure.
 *
 * <p>Its message is fixed by this client and never repeats what the network
 * layer said, so it cannot carry request details such as the key header.
 */
public final class TransportException extends OboTravelException {
    private static final long serialVersionUID = 1L;

    private final int status;
    private final Integer rpcCode;

    TransportException(String code, String message, int status, Integer rpcCode,
                       boolean retryable, Duration retryAfter) {
        super(code, message, retryable, retryAfter);
        this.status = status;
        this.rpcCode = rpcCode;
    }

    TransportException(String code, String message, int status, boolean retryable) {
        this(code, message, status, null, retryable, null);
    }

    /** The HTTP status, or 0 when there was no answer. */
    public int status() {
        return status;
    }

    /** The JSON-RPC error code, such as -32000 or -32700, when the server sent one. */
    public OptionalInt rpcCode() {
        return rpcCode == null ? OptionalInt.empty() : OptionalInt.of(rpcCode);
    }
}

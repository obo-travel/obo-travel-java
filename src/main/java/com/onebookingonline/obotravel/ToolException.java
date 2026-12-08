package com.onebookingonline.obotravel;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Duration;

/**
 * A tool answered with an error ({@code isError} true). The code is the one
 * the server sent, also when this client does not know it yet.
 */
public final class ToolException extends OboTravelException {
    private static final long serialVersionUID = 1L;

    private final String serverMessage;
    private final String suggestedAction;
    private final transient JsonNode details;
    private final String correlationId;

    ToolException(String code, String message, boolean retryable, String suggestedAction,
                  JsonNode details, String correlationId, Duration retryAfter) {
        super(code, "tool error " + code + ": " + message, retryable, retryAfter);
        this.serverMessage = message;
        this.suggestedAction = suggestedAction;
        this.details = details;
        this.correlationId = correlationId;
    }

    /** The message the server sent, without the code in front. */
    public String serverMessage() {
        return serverMessage;
    }

    /** What the server suggests doing next, or null. */
    public String suggestedAction() {
        return suggestedAction;
    }

    /** The {@code details} object the server sent; empty when it sent none. */
    public JsonNode details() {
        return details;
    }

    /** The correlation id of the call, or null. Quote it when you report a problem. */
    public String correlationId() {
        return correlationId;
    }
}

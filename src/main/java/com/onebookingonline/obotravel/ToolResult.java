package com.onebookingonline.obotravel;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * What {@link OboTravelClient#callTool} returns.
 *
 * @param name the tool name
 * @param structured {@code result.structuredContent}, or the JSON object in the
 *     text content when that is missing, or an empty object
 * @param text the text content parts joined by newlines
 * @param correlationId {@code result._meta.correlation_id}, or null; quote it when you report a problem
 * @param raw the whole JSON-RPC result object
 */
public record ToolResult(String name, JsonNode structured, String text, String correlationId, JsonNode raw) {
}

package com.onebookingonline.obotravel;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * One tool as {@code tools/list} describes it.
 *
 * @param name the tool name
 * @param description what the tool does, in the server's words
 * @param inputSchema the JSON Schema of its arguments
 * @param raw the whole tool entry
 */
public record ServerTool(String name, String description, JsonNode inputSchema, JsonNode raw) {
}

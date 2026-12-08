package com.onebookingonline.obotravel;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * What {@link OboTravelClient#initialize()} returns.
 *
 * @param protocolVersion the protocol version the server chose
 * @param serverName {@code serverInfo.name}
 * @param serverVersion {@code serverInfo.version}
 * @param instructions the text the server offers to assistants
 * @param raw the whole JSON-RPC result object
 */
public record InitializeResult(String protocolVersion, String serverName, String serverVersion,
                               String instructions, JsonNode raw) {
}

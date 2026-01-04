package com.googleapis.toolbox.server.mcp.handlers;

import com.fasterxml.jackson.databind.JsonNode;
import com.googleapis.toolbox.server.mcp.McpRequestContext;

public interface McpMethodHandler {
  String method();

  boolean supports(String protocolVersion);

  JsonNode handle(JsonNode params, McpRequestContext context);
}

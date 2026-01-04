package com.googleapis.toolbox.server.mcp.handlers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.googleapis.toolbox.core.tool.ToolRegistry;
import com.googleapis.toolbox.server.mcp.McpRequestContext;
import com.googleapis.toolbox.server.mcp.v20250618.McpToolsListResult;
import org.springframework.stereotype.Component;

@Component
public class ToolsListHandler implements McpMethodHandler {
  private final ObjectMapper objectMapper;
  private final ToolRegistry toolRegistry;

  public ToolsListHandler(ObjectMapper objectMapper, ToolRegistry toolRegistry) {
    this.objectMapper = objectMapper;
    this.toolRegistry = toolRegistry;
  }

  @Override
  public String method() {
    return "tools/list";
  }

  @Override
  public boolean supports(String protocolVersion) {
    return true;
  }

  @Override
  public JsonNode handle(JsonNode params, McpRequestContext context) {
    String toolsetName = resolveToolset(context);
    McpToolsListResult result = new McpToolsListResult(toolRegistry.listTools(toolsetName));
    return objectMapper.valueToTree(result);
  }

  private String resolveToolset(McpRequestContext context) {
    if (context == null || context.toolsetName() == null || context.toolsetName().isBlank()) {
      return "default";
    }
    return context.toolsetName();
  }
}

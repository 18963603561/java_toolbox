package com.googleapis.toolbox.server.mcp.handlers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.googleapis.toolbox.core.tool.Tool;
import com.googleapis.toolbox.core.tool.ToolRegistry;
import com.googleapis.toolbox.server.mcp.McpRequestContext;
import com.googleapis.toolbox.server.mcp.v20250618.McpContent;
import com.googleapis.toolbox.server.mcp.v20250618.McpToolsCallParams;
import com.googleapis.toolbox.server.mcp.v20250618.McpToolsCallResult;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ToolsCallHandler implements McpMethodHandler {
  private final ObjectMapper objectMapper;
  private final ToolRegistry toolRegistry;

  public ToolsCallHandler(ObjectMapper objectMapper, ToolRegistry toolRegistry) {
    this.objectMapper = objectMapper;
    this.toolRegistry = toolRegistry;
  }

  @Override
  public String method() {
    return "tools/call";
  }

  @Override
  public boolean supports(String protocolVersion) {
    return true;
  }

  @Override
  public JsonNode handle(JsonNode params, McpRequestContext context) {
    McpToolsCallParams callParams = parseToolsCallParams(params);
    if (callParams == null) {
      throw new McpMethodException(-32602, "Invalid params: tools/call requires params");
    }

    String toolName = callParams.getName();
    if (toolName == null || toolName.isBlank()) {
      throw new McpMethodException(-32602, "Invalid params: tools/call requires name");
    }

    String toolsetName = resolveToolset(context);
    JsonNode toolResult = invokeTool(toolsetName, toolName, callParams, context);

    McpContent content = buildContent(toolResult);
    McpToolsCallResult result = new McpToolsCallResult(List.of(content));
    return objectMapper.valueToTree(result);
  }

  private McpToolsCallParams parseToolsCallParams(JsonNode params) {
    if (params == null || params.isNull() || params.isMissingNode()) {
      return null;
    }
    try {
      return objectMapper.convertValue(params, McpToolsCallParams.class);
    } catch (IllegalArgumentException ex) {
      return null;
    }
  }

  private McpContent buildContent(JsonNode result) {
    McpContent content = new McpContent();
    if (result == null || result.isNull()) {
      content.setType("text");
      content.setText("null");
      return content;
    }
    if (result.isTextual()) {
      content.setType("text");
      content.setText(result.asText());
      return content;
    }
    if (result.isObject() || result.isArray()) {
      content.setType("json");
      content.setData(result);
      return content;
    }
    content.setType("text");
    content.setText(result.toString());
    return content;
  }

  private String resolveToolset(McpRequestContext context) {
    if (context == null || context.toolsetName() == null || context.toolsetName().isBlank()) {
      return "default";
    }
    return context.toolsetName();
  }

  private JsonNode invokeTool(
      String toolsetName,
      String toolName,
      McpToolsCallParams callParams,
      McpRequestContext context) {
    Tool tool = toolRegistry.get(toolsetName, toolName)
        .orElseThrow(() -> new McpMethodException(-32601, "Tool not found: " + toolName));
    String principal = context == null ? null : context.principal();
    if (!tool.isAuthorized(principal)) {
      throw new McpMethodException(-32001, "Unauthorized");
    }
    return tool.invoke(callParams.getArguments());
  }
}

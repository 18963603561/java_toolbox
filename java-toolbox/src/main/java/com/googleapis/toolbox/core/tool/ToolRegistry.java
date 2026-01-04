package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.googleapis.toolbox.server.mcp.v20250618.McpTool;
import java.util.List;
public interface ToolRegistry {
  List<McpTool> listTools(String toolsetName);

  java.util.Optional<Tool> get(String toolsetName, String name);

  JsonNode invoke(String toolsetName, String name, JsonNode arguments);
}

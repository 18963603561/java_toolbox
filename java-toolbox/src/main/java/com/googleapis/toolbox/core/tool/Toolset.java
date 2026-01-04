package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.googleapis.toolbox.server.mcp.v20250618.McpTool;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Toolset {
  private final String name;
  private final Map<String, Tool> tools;
  private volatile List<McpTool> mcpTools;

  public Toolset(String name) {
    this.name = name;
    this.tools = new ConcurrentHashMap<>();
    this.mcpTools = List.of();
  }

  public String getName() {
    return name;
  }

  public void register(Tool tool) {
    if (tool == null || tool.getName() == null || tool.getName().isBlank()) {
      return;
    }
    tools.put(tool.getName(), tool);
    rebuildMcpTools();
  }

  public Tool get(String name) {
    if (name == null) {
      return null;
    }
    return tools.get(name);
  }

  public List<McpTool> getMcpTools() {
    return mcpTools;
  }

  private void rebuildMcpTools() {
    List<McpTool> list = new ArrayList<>();
    for (Tool tool : tools.values()) {
      McpTool mcpTool = new McpTool();
      mcpTool.setName(tool.getName());
      mcpTool.setDescription(tool.getDescription());
      JsonNode inputSchema = tool.getInputSchema();
      if (inputSchema != null) {
        mcpTool.setInputSchema(inputSchema);
      }
      list.add(mcpTool);
    }
    list.sort(Comparator.comparing(McpTool::getName));
    mcpTools = List.copyOf(list);
  }
}

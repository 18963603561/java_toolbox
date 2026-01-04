package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.googleapis.toolbox.server.mcp.v20250618.McpTool;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class DefaultToolRegistry implements ToolRegistry {
  private final Map<String, Toolset> toolsets;

  public DefaultToolRegistry(List<Tool> tools) {
    this.toolsets = new ConcurrentHashMap<>();
    for (Tool tool : tools) {
      register("default", tool);
    }
  }

  @Override
  public List<McpTool> listTools(String toolsetName) {
    Toolset toolset = toolsets.get(normalizeToolset(toolsetName));
    if (toolset == null) {
      return List.of();
    }
    return toolset.getMcpTools();
  }

  @Override
  public Optional<Tool> get(String toolsetName, String name) {
    Toolset toolset = toolsets.get(normalizeToolset(toolsetName));
    if (toolset == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(toolset.get(name));
  }

  @Override
  public JsonNode invoke(String toolsetName, String name, JsonNode arguments) {
    Toolset toolset = toolsets.get(normalizeToolset(toolsetName));
    if (toolset == null) {
      throw new IllegalArgumentException("Toolset not found: " + toolsetName);
    }
    Tool tool = toolset.get(name);
    if (tool == null) {
      throw new IllegalArgumentException("Tool not found: " + name);
    }
    return tool.invoke(arguments);
  }

  public void register(String toolsetName, Tool tool) {
    if (tool == null || tool.getName() == null) {
      return;
    }
    toolsets.computeIfAbsent(normalizeToolset(toolsetName), Toolset::new)
        .register(tool);
  }

  public void register(Tool tool) {
    register("default", tool);
  }

  private String normalizeToolset(String toolsetName) {
    if (toolsetName == null || toolsetName.isBlank()) {
      return "default";
    }
    return toolsetName;
  }
}

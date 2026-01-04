package com.googleapis.toolbox.config;

import java.util.List;
import java.util.Map;

public class ToolboxConfigSchema {
  private List<ToolDefinition> tools;
  private Map<String, ToolDefinition> toolsByName;
  private List<SourceDefinition> sources;
  private Map<String, SourceDefinition> sourcesByName;
  private Map<String, ToolsetDefinition> toolsets;
  private Map<String, List<String>> toolsetRefs;

  public List<ToolDefinition> getTools() {
    return tools;
  }

  public void setTools(List<ToolDefinition> tools) {
    this.tools = tools;
  }

  public Map<String, ToolDefinition> getToolsByName() {
    return toolsByName;
  }

  public void setToolsByName(Map<String, ToolDefinition> toolsByName) {
    this.toolsByName = toolsByName;
  }

  public List<SourceDefinition> getSources() {
    return sources;
  }

  public void setSources(List<SourceDefinition> sources) {
    this.sources = sources;
  }

  public Map<String, SourceDefinition> getSourcesByName() {
    return sourcesByName;
  }

  public void setSourcesByName(Map<String, SourceDefinition> sourcesByName) {
    this.sourcesByName = sourcesByName;
  }

  public Map<String, ToolsetDefinition> getToolsets() {
    return toolsets;
  }

  public void setToolsets(Map<String, ToolsetDefinition> toolsets) {
    this.toolsets = toolsets;
  }

  public Map<String, List<String>> getToolsetRefs() {
    return toolsetRefs;
  }

  public void setToolsetRefs(Map<String, List<String>> toolsetRefs) {
    this.toolsetRefs = toolsetRefs;
  }
}

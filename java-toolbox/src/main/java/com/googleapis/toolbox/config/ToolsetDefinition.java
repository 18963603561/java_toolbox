package com.googleapis.toolbox.config;

import java.util.List;

public class ToolsetDefinition {
  private String name;
  private List<ToolDefinition> tools;
  private List<SourceDefinition> sources;
  private List<SourceDefinition> connectors;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public List<ToolDefinition> getTools() {
    return tools;
  }

  public void setTools(List<ToolDefinition> tools) {
    this.tools = tools;
  }

  public List<SourceDefinition> getSources() {
    return sources;
  }

  public void setSources(List<SourceDefinition> sources) {
    this.sources = sources;
  }

  public List<SourceDefinition> getConnectors() {
    return connectors;
  }

  public void setConnectors(List<SourceDefinition> connectors) {
    this.connectors = connectors;
  }
}

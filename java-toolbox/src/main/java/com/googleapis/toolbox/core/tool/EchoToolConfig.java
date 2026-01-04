package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.googleapis.toolbox.core.source.SourceRegistry;

public class EchoToolConfig implements ToolConfig {
  private final String name;

  public EchoToolConfig(String name) {
    this.name = name;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public String kind() {
    return "builtin.echo";
  }

  @Override
  public Tool initialize(String toolsetName, SourceRegistry sourceRegistry, ObjectMapper objectMapper) {
    return new EchoTool();
  }
}

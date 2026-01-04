package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.googleapis.toolbox.core.source.SourceRegistry;

public class StaticTextToolConfig implements ToolConfig {
  private final String name;
  private final String description;
  private final String text;

  public StaticTextToolConfig(String name, String description, String text) {
    this.name = name;
    this.description = description;
    this.text = text;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public String kind() {
    return "static";
  }

  @Override
  public Tool initialize(String toolsetName, SourceRegistry sourceRegistry, ObjectMapper objectMapper) {
    return new StaticTextTool(name, description, text);
  }
}

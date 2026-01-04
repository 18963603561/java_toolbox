package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

public class StaticTextTool implements Tool {
  private final String name;
  private final String description;
  private final String text;

  public StaticTextTool(String name, String description, String text) {
    this.name = name;
    this.description = description;
    this.text = text;
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public String getDescription() {
    return description;
  }

  @Override
  public JsonNode invoke(JsonNode arguments) {
    return JsonNodeFactory.instance.textNode(text);
  }

  @Override
  public JsonNode getInputSchema() {
    return JsonNodeFactory.instance.objectNode().put("type", "object");
  }
}

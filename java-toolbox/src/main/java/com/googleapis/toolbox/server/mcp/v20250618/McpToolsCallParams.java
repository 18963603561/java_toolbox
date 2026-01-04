package com.googleapis.toolbox.server.mcp.v20250618;

import com.fasterxml.jackson.databind.JsonNode;

public class McpToolsCallParams {
  private String name;
  private JsonNode arguments;

  public McpToolsCallParams() {
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public JsonNode getArguments() {
    return arguments;
  }

  public void setArguments(JsonNode arguments) {
    this.arguments = arguments;
  }
}

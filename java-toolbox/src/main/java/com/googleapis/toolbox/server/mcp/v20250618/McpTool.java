package com.googleapis.toolbox.server.mcp.v20250618;

import com.fasterxml.jackson.databind.JsonNode;

public class McpTool {
  private String name;
  private String description;
  private JsonNode inputSchema;

  public McpTool() {
  }

  public McpTool(String name, String description) {
    this.name = name;
    this.description = description;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public JsonNode getInputSchema() {
    return inputSchema;
  }

  public void setInputSchema(JsonNode inputSchema) {
    this.inputSchema = inputSchema;
  }
}

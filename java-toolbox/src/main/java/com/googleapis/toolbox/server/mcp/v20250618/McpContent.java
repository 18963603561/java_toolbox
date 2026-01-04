package com.googleapis.toolbox.server.mcp.v20250618;

public class McpContent {
  private String type;
  private String text;
  private com.fasterxml.jackson.databind.JsonNode data;

  public McpContent() {
  }

  public McpContent(String type, String text) {
    this.type = type;
    this.text = text;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getText() {
    return text;
  }

  public void setText(String text) {
    this.text = text;
  }

  public com.fasterxml.jackson.databind.JsonNode getData() {
    return data;
  }

  public void setData(com.fasterxml.jackson.databind.JsonNode data) {
    this.data = data;
  }
}

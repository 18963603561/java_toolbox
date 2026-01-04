package com.googleapis.toolbox.server.mcp.handlers;

import com.fasterxml.jackson.databind.JsonNode;

public class McpMethodException extends RuntimeException {
  private final int code;
  private final JsonNode data;

  public McpMethodException(int code, String message) {
    this(code, message, null);
  }

  public McpMethodException(int code, String message, JsonNode data) {
    super(message);
    this.code = code;
    this.data = data;
  }

  public int getCode() {
    return code;
  }

  public JsonNode getData() {
    return data;
  }
}

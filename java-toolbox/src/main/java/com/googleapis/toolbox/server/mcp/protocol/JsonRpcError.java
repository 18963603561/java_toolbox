package com.googleapis.toolbox.server.mcp.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class JsonRpcError {
  private int code;
  private String message;
  private JsonNode data;

  public JsonRpcError() {
  }

  public JsonRpcError(int code, String message) {
    this.code = code;
    this.message = message;
  }

  public JsonRpcError(int code, String message, JsonNode data) {
    this.code = code;
    this.message = message;
    this.data = data;
  }

  public int getCode() {
    return code;
  }

  public void setCode(int code) {
    this.code = code;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public JsonNode getData() {
    return data;
  }

  public void setData(JsonNode data) {
    this.data = data;
  }
}

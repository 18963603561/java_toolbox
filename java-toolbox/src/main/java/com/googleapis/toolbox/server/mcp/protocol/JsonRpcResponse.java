package com.googleapis.toolbox.server.mcp.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class JsonRpcResponse {
  private String jsonrpc;
  private JsonNode id;
  private JsonNode result;
  private JsonRpcError error;

  public JsonRpcResponse() {
  }

  public static JsonRpcResponse success(JsonNode id, JsonNode result) {
    JsonRpcResponse response = new JsonRpcResponse();
    response.jsonrpc = "2.0";
    response.id = id;
    response.result = result;
    return response;
  }

  public static JsonRpcResponse error(JsonNode id, JsonRpcError error) {
    JsonRpcResponse response = new JsonRpcResponse();
    response.jsonrpc = "2.0";
    response.id = id;
    response.error = error;
    return response;
  }

  public String getJsonrpc() {
    return jsonrpc;
  }

  public void setJsonrpc(String jsonrpc) {
    this.jsonrpc = jsonrpc;
  }

  public JsonNode getId() {
    return id;
  }

  public void setId(JsonNode id) {
    this.id = id;
  }

  public JsonNode getResult() {
    return result;
  }

  public void setResult(JsonNode result) {
    this.result = result;
  }

  public JsonRpcError getError() {
    return error;
  }

  public void setError(JsonRpcError error) {
    this.error = error;
  }
}

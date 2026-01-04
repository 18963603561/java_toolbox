package com.googleapis.toolbox.server.mcp.protocol;

import com.fasterxml.jackson.databind.JsonNode;

public class JsonRpcRequest {
  private String jsonrpc;
  private JsonNode id;
  private String method;
  private JsonNode params;

  public JsonRpcRequest() {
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

  public String getMethod() {
    return method;
  }

  public void setMethod(String method) {
    this.method = method;
  }

  public JsonNode getParams() {
    return params;
  }

  public void setParams(JsonNode params) {
    this.params = params;
  }
}

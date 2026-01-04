package com.googleapis.toolbox.server.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.googleapis.toolbox.core.tool.DefaultToolRegistry;
import com.googleapis.toolbox.core.tool.EchoTool;
import com.googleapis.toolbox.server.mcp.handlers.InitializeHandler;
import com.googleapis.toolbox.server.mcp.handlers.McpHandlerRegistry;
import com.googleapis.toolbox.server.mcp.handlers.ToolsCallHandler;
import com.googleapis.toolbox.server.mcp.handlers.ToolsListHandler;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcRequest;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcResponse;
import com.googleapis.toolbox.telemetry.TelemetryService;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class McpRequestHandlerTest {
  @Test
  void toolsCallEchoReturnsText() {
    ObjectMapper objectMapper = new ObjectMapper();
    DefaultToolRegistry registry = new DefaultToolRegistry(List.of(new EchoTool()));
    McpHandlerRegistry handlerRegistry = new McpHandlerRegistry(List.of(
        new InitializeHandler(objectMapper),
        new ToolsListHandler(objectMapper, registry),
        new ToolsCallHandler(objectMapper, registry)));
    TelemetryService telemetryService = (method, version, toolset, transport, outcome, durationMs) -> {};
    McpRequestHandler handler = new McpRequestHandler(handlerRegistry, telemetryService);

    ObjectNode params = objectMapper.createObjectNode();
    params.put("name", "echo");
    ObjectNode arguments = params.putObject("arguments");
    arguments.put("text", "hello");

    JsonRpcRequest request = new JsonRpcRequest();
    request.setJsonrpc("2.0");
    request.setId(objectMapper.getNodeFactory().numberNode(1));
    request.setMethod("tools/call");
    request.setParams(params);

    JsonRpcResponse response = handler.handle(request);
    assertNotNull(response.getResult());
    assertEquals("hello", response.getResult().path("content").path(0).path("text").asText());
  }
}

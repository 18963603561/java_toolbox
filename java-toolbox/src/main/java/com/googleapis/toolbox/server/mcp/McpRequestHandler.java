package com.googleapis.toolbox.server.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.googleapis.toolbox.server.mcp.handlers.McpHandlerRegistry;
import com.googleapis.toolbox.server.mcp.handlers.McpMethodException;
import com.googleapis.toolbox.server.mcp.handlers.McpMethodHandler;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcError;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcRequest;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcResponse;
import com.googleapis.toolbox.telemetry.TelemetryService;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class McpRequestHandler {
  private final McpHandlerRegistry handlerRegistry;
  private final TelemetryService telemetryService;

  public McpRequestHandler(McpHandlerRegistry handlerRegistry, TelemetryService telemetryService) {
    this.handlerRegistry = handlerRegistry;
    this.telemetryService = telemetryService;
  }

  public JsonRpcResponse handle(JsonRpcRequest request) {
    return handle(request, null, null, null, "unknown", null);
  }

  public JsonRpcResponse handle(JsonRpcRequest request, String protocolVersion) {
    return handle(request, protocolVersion, null, null, "unknown", null);
  }

  public JsonRpcResponse handle(
      JsonRpcRequest request,
      String protocolVersion,
      String toolsetName) {
    return handle(request, protocolVersion, toolsetName, null, "unknown", null);
  }

  public JsonRpcResponse handle(
      JsonRpcRequest request,
      String protocolVersion,
      String toolsetName,
      String sessionId) {
    return handle(request, protocolVersion, toolsetName, sessionId, "unknown", null);
  }

  public JsonRpcResponse handle(
      JsonRpcRequest request,
      String protocolVersion,
      String toolsetName,
      String sessionId,
      String transport,
      String principal) {
    McpRequestContext context = new McpRequestContext(
        protocolVersion, toolsetName, sessionId, transport, principal);
    return handle(request, context);
  }

  public JsonRpcResponse handle(JsonRpcRequest request, McpRequestContext context) {
    long start = System.nanoTime();
    String method = request == null ? "unknown" : request.getMethod();
    String outcome = "success";
    if (context == null) {
      context = new McpRequestContext(null, null, null, "unknown", null);
    }
    String protocolVersion = context.protocolVersion();
    String toolsetName = context.toolsetName();
    String transport = context.transport();
    try {
      Optional<McpMethodHandler> handler = handlerRegistry.find(method, protocolVersion);
      if (handler.isEmpty()) {
        outcome = "error";
        JsonRpcError error = new JsonRpcError(-32601, "Method not found");
        return JsonRpcResponse.error(request.getId(), error);
      }
      JsonNode result = handler.get().handle(request.getParams(), context);
      return JsonRpcResponse.success(request.getId(), result);
    } catch (McpMethodException ex) {
      outcome = "error";
      JsonRpcError error = new JsonRpcError(ex.getCode(), ex.getMessage(), ex.getData());
      return JsonRpcResponse.error(request.getId(), error);
    } catch (RuntimeException ex) {
      outcome = "error";
      throw ex;
    } finally {
      long durationMs = Math.max(0, (System.nanoTime() - start) / 1_000_000);
      telemetryService.recordRequest(method, protocolVersion, toolsetName, transport, outcome, durationMs);
    }
  }
}

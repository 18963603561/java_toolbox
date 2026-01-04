package com.googleapis.toolbox.server.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcRequest;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcResponse;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcError;
import com.googleapis.toolbox.auth.AuthContext;
import com.googleapis.toolbox.auth.AuthFilter;
import com.googleapis.toolbox.server.mcp.sse.McpSseSessionManager;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class McpController {
  private final ObjectMapper objectMapper;
  private final McpSseSessionManager sessionManager;
  private final McpRequestHandler requestHandler;

  public McpController(
      ObjectMapper objectMapper,
      McpSseSessionManager sessionManager,
      McpRequestHandler requestHandler) {
    this.objectMapper = objectMapper;
    this.sessionManager = sessionManager;
    this.requestHandler = requestHandler;
  }

  @GetMapping(path = "/mcp", produces = MediaType.TEXT_PLAIN_VALUE)
  public ResponseEntity<String> methodNotAllowed() {
    return methodNotAllowedResponse();
  }

  @GetMapping(path = "/mcp/{toolsetName}", produces = MediaType.TEXT_PLAIN_VALUE)
  public ResponseEntity<String> methodNotAllowedForToolset(@PathVariable String toolsetName) {
    return methodNotAllowedResponse();
  }

  @PostMapping(path = "/mcp", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> handle(
      @RequestBody JsonNode body,
      @RequestHeader(value = "MCP-Protocol-Version", required = false) String protocolVersion,
      @RequestHeader(value = "Mcp-Session-Id", required = false) String sessionIdHeader,
      @RequestParam(value = "sessionId", required = false) String sessionIdParam,
      HttpServletRequest httpRequest) {
    String sessionId = resolveSessionId(sessionIdHeader, sessionIdParam);
    return handleRequest(body, protocolVersion, sessionId, null, httpRequest);
  }

  @PostMapping(
      path = "/mcp/{toolsetName}",
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> handleToolset(
      @PathVariable String toolsetName,
      @RequestBody JsonNode body,
      @RequestHeader(value = "MCP-Protocol-Version", required = false) String protocolVersion,
      @RequestHeader(value = "Mcp-Session-Id", required = false) String sessionIdHeader,
      @RequestParam(value = "sessionId", required = false) String sessionIdParam,
      HttpServletRequest httpRequest) {
    String sessionId = resolveSessionId(sessionIdHeader, sessionIdParam);
    return handleRequest(body, protocolVersion, sessionId, toolsetName, httpRequest);
  }

  private ResponseEntity<?> handleRequest(
      JsonNode body,
      String protocolVersion,
      String sessionId,
      String toolsetName,
      HttpServletRequest httpRequest) {
    if (body == null || body.isNull()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
    }
    if (body.isArray()) {
      JsonRpcError error = new JsonRpcError(-32600, "Invalid Request");
      JsonRpcResponse response = JsonRpcResponse.error(JsonNodeFactory.instance.nullNode(), error);
      return ResponseEntity.ok(response);
    }
    if (!body.isObject()) {
      JsonRpcError error = new JsonRpcError(-32600, "Invalid Request");
      JsonRpcResponse response = JsonRpcResponse.error(JsonNodeFactory.instance.nullNode(), error);
      return ResponseEntity.ok(response);
    }

    JsonRpcRequest request;
    try {
      request = objectMapper.treeToValue(body, JsonRpcRequest.class);
    } catch (Exception ex) {
      JsonRpcError error = new JsonRpcError(-32600, "Invalid Request");
      JsonRpcResponse response = JsonRpcResponse.error(JsonNodeFactory.instance.nullNode(), error);
      return ResponseEntity.ok(response);
    }

    if (request.getId() == null || request.getId().isNull()) {
      return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    AuthContext authContext = httpRequest == null
        ? null
        : (AuthContext) httpRequest.getAttribute(AuthFilter.AUTH_CONTEXT_ATTRIBUTE);
    String principal = authContext == null ? null : authContext.principal();
    McpRequestContext context = new McpRequestContext(
        protocolVersion, toolsetName, sessionId, "http", principal);
    JsonRpcResponse response = requestHandler.handle(request, context);
    return sendSseIfRequested(sessionId, response);
  }

  private ResponseEntity<JsonRpcResponse> sendSseIfRequested(String sessionId, JsonRpcResponse response) {
    if (sessionId != null && sessionManager.hasSession(sessionId)) {
      try {
        String json = objectMapper.writeValueAsString(response);
        sessionManager.sendMessage(sessionId, json);
      } catch (Exception ex) {
        // ignore SSE failures to keep HTTP response intact
      }
    }
    return ResponseEntity.ok(response);
  }

  private ResponseEntity<String> methodNotAllowedResponse() {
    return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
        .body("toolbox does not support streaming in streamable HTTP transport");
  }

  private String resolveSessionId(String sessionIdHeader, String sessionIdParam) {
    if (sessionIdHeader != null && !sessionIdHeader.isBlank()) {
      return sessionIdHeader;
    }
    return sessionIdParam;
  }
}

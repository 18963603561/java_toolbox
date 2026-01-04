package com.googleapis.toolbox.server.mcp.handlers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.googleapis.toolbox.server.mcp.McpRequestContext;
import com.googleapis.toolbox.server.mcp.v20250618.McpCapabilities;
import com.googleapis.toolbox.server.mcp.v20250618.McpInitializeParams;
import com.googleapis.toolbox.server.mcp.v20250618.McpInitializeResult;
import com.googleapis.toolbox.server.mcp.v20250618.McpServerInfo;
import com.googleapis.toolbox.server.mcp.version.McpProtocolVersion;
import org.springframework.stereotype.Component;

@Component
public class InitializeHandler implements McpMethodHandler {
  private final ObjectMapper objectMapper;

  public InitializeHandler(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @Override
  public String method() {
    return "initialize";
  }

  @Override
  public boolean supports(String protocolVersion) {
    return true;
  }

  @Override
  public JsonNode handle(JsonNode params, McpRequestContext context) {
    McpInitializeParams initParams = parseInitializeParams(params);
    McpProtocolVersion negotiated;
    try {
      negotiated = McpProtocolVersion.negotiate(
          context.protocolVersion(),
          initParams.getProtocolVersion());
    } catch (IllegalArgumentException ex) {
      throw new McpMethodException(-32600, ex.getMessage());
    }

    McpInitializeResult result = new McpInitializeResult();
    result.setProtocolVersion(negotiated.getValue());
    McpServerInfo serverInfo = new McpServerInfo();
    serverInfo.setName("java-toolbox");
    serverInfo.setVersion("0.1.0");
    result.setServerInfo(serverInfo);
    result.setCapabilities(new McpCapabilities());

    return objectMapper.valueToTree(result);
  }

  private McpInitializeParams parseInitializeParams(JsonNode params) {
    if (params == null || params.isNull() || params.isMissingNode()) {
      return new McpInitializeParams();
    }
    try {
      return objectMapper.convertValue(params, McpInitializeParams.class);
    } catch (IllegalArgumentException ex) {
      return new McpInitializeParams();
    }
  }
}

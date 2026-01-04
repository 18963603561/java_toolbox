package com.googleapis.toolbox.server.mcp.v20250618;

public class McpInitializeParams {
  private String protocolVersion;
  private McpClientInfo clientInfo;
  private McpCapabilities capabilities;

  public McpInitializeParams() {
  }

  public String getProtocolVersion() {
    return protocolVersion;
  }

  public void setProtocolVersion(String protocolVersion) {
    this.protocolVersion = protocolVersion;
  }

  public McpClientInfo getClientInfo() {
    return clientInfo;
  }

  public void setClientInfo(McpClientInfo clientInfo) {
    this.clientInfo = clientInfo;
  }

  public McpCapabilities getCapabilities() {
    return capabilities;
  }

  public void setCapabilities(McpCapabilities capabilities) {
    this.capabilities = capabilities;
  }
}

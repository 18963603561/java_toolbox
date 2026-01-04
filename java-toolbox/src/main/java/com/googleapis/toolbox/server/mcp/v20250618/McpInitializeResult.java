package com.googleapis.toolbox.server.mcp.v20250618;

public class McpInitializeResult {
  private String protocolVersion;
  private McpServerInfo serverInfo;
  private McpCapabilities capabilities;

  public McpInitializeResult() {
  }

  public String getProtocolVersion() {
    return protocolVersion;
  }

  public void setProtocolVersion(String protocolVersion) {
    this.protocolVersion = protocolVersion;
  }

  public McpServerInfo getServerInfo() {
    return serverInfo;
  }

  public void setServerInfo(McpServerInfo serverInfo) {
    this.serverInfo = serverInfo;
  }

  public McpCapabilities getCapabilities() {
    return capabilities;
  }

  public void setCapabilities(McpCapabilities capabilities) {
    this.capabilities = capabilities;
  }
}

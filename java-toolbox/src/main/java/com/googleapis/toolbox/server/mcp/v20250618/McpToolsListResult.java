package com.googleapis.toolbox.server.mcp.v20250618;

import java.util.List;

public class McpToolsListResult {
  private List<McpTool> tools;

  public McpToolsListResult() {
  }

  public McpToolsListResult(List<McpTool> tools) {
    this.tools = tools;
  }

  public List<McpTool> getTools() {
    return tools;
  }

  public void setTools(List<McpTool> tools) {
    this.tools = tools;
  }
}

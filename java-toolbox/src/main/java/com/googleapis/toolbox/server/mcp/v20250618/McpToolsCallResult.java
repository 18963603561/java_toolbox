package com.googleapis.toolbox.server.mcp.v20250618;

import java.util.List;

public class McpToolsCallResult {
  private List<McpContent> content;

  public McpToolsCallResult() {
  }

  public McpToolsCallResult(List<McpContent> content) {
    this.content = content;
  }

  public List<McpContent> getContent() {
    return content;
  }

  public void setContent(List<McpContent> content) {
    this.content = content;
  }
}

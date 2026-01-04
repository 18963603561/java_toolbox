package com.googleapis.toolbox.server.mcp.version;

import java.util.Optional;

public enum McpProtocolVersion {
  V20241105("2024-11-05"),
  V20250326("2025-03-26"),
  V20250618("2025-06-18");

  private final String value;

  McpProtocolVersion(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }

  public static Optional<McpProtocolVersion> parse(String headerValue) {
    if (headerValue == null || headerValue.isBlank()) {
      return Optional.empty();
    }
    for (McpProtocolVersion version : values()) {
      if (version.value.equals(headerValue.trim())) {
        return Optional.of(version);
      }
    }
    throw new IllegalArgumentException("Unsupported MCP protocol version: " + headerValue);
  }

  public static McpProtocolVersion negotiate(String headerValue, String paramsProtocolVersion) {
    Optional<McpProtocolVersion> headerVersion = parse(headerValue);
    if (headerVersion.isPresent()) {
      return headerVersion.get();
    }

    Optional<McpProtocolVersion> paramsVersion = parse(paramsProtocolVersion);
    if (paramsVersion.isPresent()) {
      return paramsVersion.get();
    }

    return V20250618;
  }
}

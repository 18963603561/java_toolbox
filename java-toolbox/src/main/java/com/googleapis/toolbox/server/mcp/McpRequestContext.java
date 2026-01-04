package com.googleapis.toolbox.server.mcp;

public record McpRequestContext(
    String protocolVersion,
    String toolsetName,
    String sessionId,
    String transport,
    String principal) {}

package com.googleapis.toolbox.server.stdio;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.googleapis.toolbox.server.mcp.McpRequestHandler;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcRequest;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

public class StdioRunner {
  private final ObjectMapper objectMapper;
  private final McpRequestHandler requestHandler;

  public StdioRunner(ObjectMapper objectMapper, McpRequestHandler requestHandler) {
    this.objectMapper = objectMapper;
    this.requestHandler = requestHandler;
  }

  public void run() {
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
         PrintWriter writer = new PrintWriter(System.out, true)) {
      String line;
      while ((line = reader.readLine()) != null) {
        if (line.isBlank()) {
          continue;
        }
        JsonRpcRequest request;
        try {
          request = objectMapper.readValue(line, JsonRpcRequest.class);
        } catch (IOException ex) {
          continue;
        }
        JsonRpcResponse response = requestHandler.handle(request, null, null, null, "stdio", null);
        String json = objectMapper.writeValueAsString(response);
        writer.println(json);
      }
    } catch (IOException ex) {
      // no-op for MVP
    }
  }
}

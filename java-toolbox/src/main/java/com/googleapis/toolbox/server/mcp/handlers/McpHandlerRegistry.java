package com.googleapis.toolbox.server.mcp.handlers;

import com.googleapis.toolbox.server.mcp.version.McpProtocolVersion;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class McpHandlerRegistry {
  private final List<McpMethodHandler> handlers;

  public McpHandlerRegistry(List<McpMethodHandler> handlers) {
    this.handlers = handlers;
    validateNoConflicts(handlers);
  }

  public Optional<McpMethodHandler> find(String method, String protocolVersion) {
    if (method == null || method.isBlank()) {
      return Optional.empty();
    }
    return handlers.stream()
        .filter(handler -> method.equals(handler.method()))
        .filter(handler -> handler.supports(protocolVersion))
        .findFirst();
  }

  private void validateNoConflicts(List<McpMethodHandler> handlers) {
    Map<String, List<McpMethodHandler>> byMethod = new HashMap<>();
    for (McpMethodHandler handler : handlers) {
      byMethod.computeIfAbsent(handler.method(), key -> new ArrayList<>()).add(handler);
    }

    List<String> versionsToCheck = new ArrayList<>();
    versionsToCheck.add(null);
    for (McpProtocolVersion version : EnumSet.allOf(McpProtocolVersion.class)) {
      versionsToCheck.add(version.getValue());
    }

    for (Map.Entry<String, List<McpMethodHandler>> entry : byMethod.entrySet()) {
      String method = entry.getKey();
      List<McpMethodHandler> methodHandlers = entry.getValue();
      if (methodHandlers.size() < 2) {
        continue;
      }
      for (String version : versionsToCheck) {
        long count = methodHandlers.stream()
            .filter(handler -> handler.supports(version))
            .count();
        if (count > 1) {
          String versionLabel = version == null ? "<default>" : version;
          throw new IllegalStateException(
              "Multiple MCP handlers registered for method '" + method
                  + "' and version '" + versionLabel + "'");
        }
      }
    }
  }
}

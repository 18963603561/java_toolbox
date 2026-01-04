package com.googleapis.toolbox.core.tool;

import com.googleapis.toolbox.config.ToolDefinition;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class EchoToolConfigFactory implements ToolConfigFactory {
  private static final Set<String> SUPPORTED_KINDS = Set.of("builtin.echo", "echo");

  @Override
  public Set<String> kinds() {
    return SUPPORTED_KINDS;
  }

  @Override
  public ToolConfig create(ToolDefinition definition) {
    String name = definition == null ? null : definition.getName();
    if (name == null || name.isBlank()) {
      name = "echo";
    }
    return new EchoToolConfig(name);
  }
}

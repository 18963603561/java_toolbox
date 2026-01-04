package com.googleapis.toolbox.core.tool;

import com.googleapis.toolbox.config.ToolDefinition;
import java.util.Set;

public interface ToolConfigFactory {
  Set<String> kinds();

  ToolConfig create(ToolDefinition definition);
}

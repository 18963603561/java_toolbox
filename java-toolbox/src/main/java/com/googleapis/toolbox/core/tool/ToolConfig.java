package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.googleapis.toolbox.core.source.SourceRegistry;

public interface ToolConfig {
  String name();

  String kind();

  Tool initialize(String toolsetName, SourceRegistry sourceRegistry, ObjectMapper objectMapper);
}

package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.googleapis.toolbox.core.source.Source;
import com.googleapis.toolbox.core.source.SourceRegistry;
import com.googleapis.toolbox.core.source.jdbc.JdbcSource;

public class SqlQueryToolConfig implements ToolConfig {
  private final String name;
  private final String description;
  private final String sourceName;

  public SqlQueryToolConfig(String name, String description, String sourceName) {
    this.name = name;
    this.description = description;
    this.sourceName = sourceName;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public String kind() {
    return "source.sqlQuery";
  }

  @Override
  public Tool initialize(String toolsetName, SourceRegistry sourceRegistry, ObjectMapper objectMapper) {
    if (sourceName == null || sourceName.isBlank()) {
      throw new IllegalStateException("sqlQuery tool requires source: " + name);
    }
    Source source = sourceRegistry.getSource(toolsetName, sourceName)
        .orElseThrow(() -> new IllegalStateException(
            "Source not found for tool " + name + ": " + sourceName));
    if (!(source instanceof JdbcSource)) {
      throw new IllegalStateException("Source type not supported for sqlQuery tool: " + source.type());
    }
    String resolvedDescription = description == null || description.isBlank()
        ? name + " tool"
        : description;
    return new SqlQueryTool(name, resolvedDescription, (JdbcSource) source, objectMapper);
  }
}

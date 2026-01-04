package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.googleapis.toolbox.config.ToolParameterDefinition;
import com.googleapis.toolbox.core.source.Source;
import com.googleapis.toolbox.core.source.SourceRegistry;
import com.googleapis.toolbox.core.source.jdbc.JdbcSource;
import java.util.List;

public class SqlTemplateToolConfig implements ToolConfig {
  private final String name;
  private final String description;
  private final String sourceName;
  private final String statement;
  private final List<ToolParameterDefinition> parameters;

  public SqlTemplateToolConfig(
      String name,
      String description,
      String sourceName,
      String statement,
      List<ToolParameterDefinition> parameters) {
    this.name = name;
    this.description = description;
    this.sourceName = sourceName;
    this.statement = statement;
    this.parameters = parameters;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public String kind() {
    return "source.sqlTemplate";
  }

  @Override
  public Tool initialize(String toolsetName, SourceRegistry sourceRegistry, ObjectMapper objectMapper) {
    if (sourceName == null || sourceName.isBlank()) {
      throw new IllegalStateException("sqlTemplate tool requires source: " + name);
    }
    Source source = sourceRegistry.getSource(toolsetName, sourceName)
        .orElseThrow(() -> new IllegalStateException(
            "Source not found for tool " + name + ": " + sourceName));
    if (!(source instanceof JdbcSource)) {
      throw new IllegalStateException("Source type not supported for sqlTemplate tool: " + source.type());
    }
    if (statement == null || statement.isBlank()) {
      throw new IllegalStateException("sqlTemplate tool requires statement: " + name);
    }
    String resolvedDescription = description == null || description.isBlank()
        ? name + " tool"
        : description;
    return new SqlTemplateTool(
        name,
        resolvedDescription,
        statement,
        parameters,
        (JdbcSource) source,
        objectMapper);
  }
}

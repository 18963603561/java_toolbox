package com.googleapis.toolbox.core.tool;

import com.googleapis.toolbox.config.ToolDefinition;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class SqlTemplateToolConfigFactory implements ToolConfigFactory {
  private static final Set<String> SUPPORTED_KINDS =
      Set.of("source.sqlTemplate", "postgres-sql", "sql-template");

  @Override
  public Set<String> kinds() {
    return SUPPORTED_KINDS;
  }

  @Override
  public ToolConfig create(ToolDefinition definition) {
    if (definition == null || definition.getName() == null || definition.getName().isBlank()) {
      throw new IllegalStateException("sqlTemplate tool requires name");
    }
    return new SqlTemplateToolConfig(
        definition.getName(),
        definition.getDescription(),
        definition.getSource(),
        definition.getStatement(),
        definition.getParameters());
  }
}

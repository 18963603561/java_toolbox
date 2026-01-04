package com.googleapis.toolbox.core.source.jdbc;

import com.googleapis.toolbox.config.SourceDefinition;
import com.googleapis.toolbox.core.source.SourceConfig;
import com.googleapis.toolbox.core.source.SourceConfigFactory;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class JdbcSourceConfigFactory implements SourceConfigFactory {
  private static final Set<String> SUPPORTED_KINDS = Set.of("jdbc", "postgres", "postgresql");

  @Override
  public Set<String> kinds() {
    return SUPPORTED_KINDS;
  }

  @Override
  public SourceConfig create(String name, String kind, SourceDefinition definition) {
    String normalized = kind == null ? "" : kind.toLowerCase(Locale.ROOT);
    String jdbcUrl = getConfigString(definition, "url", null);
    if ((jdbcUrl == null || jdbcUrl.isBlank())
        && ("postgres".equals(normalized) || "postgresql".equals(normalized))) {
      String host = getConfigString(definition, "host", "127.0.0.1");
      String port = getConfigString(definition, "port", "5432");
      String database = getConfigString(definition, "database", "");
      jdbcUrl = "jdbc:postgresql://" + host + ":" + port + "/" + database;
    }
    return new JdbcSourceConfig(
        name,
        normalized.isBlank() ? "jdbc" : normalized,
        jdbcUrl,
        getConfigString(definition, "user", null),
        getConfigString(definition, "password", null),
        getConfigString(definition, "driver", null),
        getConfigInt(definition, "timeoutSeconds", 5),
        getConfigInt(definition, "maxRows", 100));
  }

  private String getConfigString(SourceDefinition definition, String key, String defaultValue) {
    if (definition == null) {
      return defaultValue;
    }
    Map<String, Object> config = definition.getConfig();
    if (config != null && config.get(key) != null) {
      String value = config.get(key).toString();
      return value.isBlank() ? defaultValue : value;
    }
    Map<String, Object> extras = definition.getExtras();
    if (extras != null && extras.get(key) != null) {
      String value = extras.get(key).toString();
      return value.isBlank() ? defaultValue : value;
    }
    return defaultValue;
  }

  private int getConfigInt(SourceDefinition definition, String key, int defaultValue) {
    String value = getConfigString(definition, key, null);
    if (value == null || value.isBlank()) {
      return defaultValue;
    }
    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException ex) {
      return defaultValue;
    }
  }
}

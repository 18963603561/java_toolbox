package com.googleapis.toolbox.core.source.jdbc;

import com.googleapis.toolbox.core.source.Source;
import com.googleapis.toolbox.core.source.SourceConfig;

public class JdbcSourceConfig implements SourceConfig {
  private final String name;
  private final String kind;
  private final String jdbcUrl;
  private final String username;
  private final String password;
  private final String driverClass;
  private final int queryTimeoutSeconds;
  private final int maxRows;

  public JdbcSourceConfig(
      String name,
      String kind,
      String jdbcUrl,
      String username,
      String password,
      String driverClass,
      int queryTimeoutSeconds,
      int maxRows) {
    this.name = name;
    this.kind = kind;
    this.jdbcUrl = jdbcUrl;
    this.username = username;
    this.password = password;
    this.driverClass = driverClass;
    this.queryTimeoutSeconds = queryTimeoutSeconds;
    this.maxRows = maxRows;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public String kind() {
    return kind;
  }

  @Override
  public Source initialize() {
    return new JdbcSource(
        name,
        jdbcUrl,
        username,
        password,
        driverClass,
        queryTimeoutSeconds,
        maxRows);
  }
}

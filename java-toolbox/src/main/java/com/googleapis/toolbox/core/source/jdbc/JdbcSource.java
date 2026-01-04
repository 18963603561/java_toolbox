package com.googleapis.toolbox.core.source.jdbc;

import com.googleapis.toolbox.core.source.Source;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class JdbcSource implements Source {
  private final String name;
  private final String jdbcUrl;
  private final String username;
  private final String password;
  private final String driverClass;
  private final int queryTimeoutSeconds;
  private final int maxRows;

  public JdbcSource(
      String name,
      String jdbcUrl,
      String username,
      String password,
      String driverClass,
      int queryTimeoutSeconds,
      int maxRows) {
    this.name = name;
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
  public String type() {
    return "jdbc";
  }

  public int getQueryTimeoutSeconds() {
    return queryTimeoutSeconds;
  }

  public int getMaxRows() {
    return maxRows;
  }

  public Connection openConnection() throws SQLException {
    if (driverClass != null && !driverClass.isBlank()) {
      try {
        Class.forName(driverClass);
      } catch (ClassNotFoundException ex) {
        throw new SQLException("JDBC driver class not found: " + driverClass, ex);
      }
    }
    if (username == null) {
      return DriverManager.getConnection(jdbcUrl);
    }
    return DriverManager.getConnection(jdbcUrl, username, password);
  }
}

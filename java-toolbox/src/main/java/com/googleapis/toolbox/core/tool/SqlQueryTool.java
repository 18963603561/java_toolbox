package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.googleapis.toolbox.core.source.jdbc.JdbcSource;
import com.googleapis.toolbox.server.mcp.handlers.McpMethodException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.Locale;
import java.util.regex.Pattern;

public class SqlQueryTool implements Tool {
  private static final Pattern WRITE_KEYWORDS = Pattern.compile(
      "\\b(insert|update|delete|drop|alter|create|truncate)\\b",
      Pattern.CASE_INSENSITIVE);

  private final String name;
  private final String description;
  private final JdbcSource source;
  private final ObjectMapper objectMapper;

  public SqlQueryTool(String name, String description, JdbcSource source, ObjectMapper objectMapper) {
    this.name = name;
    this.description = description;
    this.source = source;
    this.objectMapper = objectMapper;
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public String getDescription() {
    return description;
  }

  @Override
  public JsonNode invoke(JsonNode arguments) {
    if (arguments == null || arguments.get("sql") == null || !arguments.get("sql").isTextual()) {
      throw new McpMethodException(-32602, "Invalid params: sql must be a string");
    }
    String sql = arguments.get("sql").asText();
    String trimmed = sql.trim();
    if (trimmed.isEmpty()) {
      throw new McpMethodException(-32602, "Invalid params: sql must be a string");
    }
    String normalized = trimmed.toLowerCase(Locale.ROOT);
    if (!normalized.startsWith("select")) {
      throw new McpMethodException(-32602, "Only SELECT queries are allowed");
    }
    int semicolon = trimmed.indexOf(';');
    if (semicolon >= 0) {
      String after = trimmed.substring(semicolon + 1);
      if (!after.isBlank()) {
        throw new McpMethodException(-32602, "Multiple statements are not allowed");
      }
      trimmed = trimmed.substring(0, semicolon).trim();
    }
    String scanTarget = trimmed.replaceAll("'[^']*'", " ").replaceAll("\"[^\"]*\"", " ");
    if (WRITE_KEYWORDS.matcher(scanTarget).find()) {
      throw new McpMethodException(-32602, "Write operations are not allowed");
    }

    try (Connection connection = source.openConnection();
         Statement statement = connection.createStatement()) {
      statement.setMaxRows(source.getMaxRows());
      statement.setQueryTimeout(source.getQueryTimeoutSeconds());
      try (ResultSet resultSet = statement.executeQuery(trimmed)) {
        return toResult(resultSet);
      }
    } catch (Exception ex) {
      throw new McpMethodException(-32603, "Query failed: " + ex.getMessage());
    }
  }

  @Override
  public JsonNode getInputSchema() {
    ObjectNode schema = JsonNodeFactory.instance.objectNode();
    schema.put("type", "object");
    ObjectNode properties = schema.putObject("properties");
    ObjectNode sqlNode = properties.putObject("sql");
    sqlNode.put("type", "string");
    sqlNode.put("description", "SQL query (SELECT only)");
    schema.putArray("required").add("sql");
    return schema;
  }

  private JsonNode toResult(ResultSet resultSet) throws Exception {
    ResultSetMetaData meta = resultSet.getMetaData();
    int columnCount = meta.getColumnCount();
    ArrayNode columns = objectMapper.createArrayNode();
    for (int i = 1; i <= columnCount; i++) {
      columns.add(meta.getColumnLabel(i));
    }
    ArrayNode rows = objectMapper.createArrayNode();
    int rowCount = 0;
    while (resultSet.next()) {
      ObjectNode row = objectMapper.createObjectNode();
      for (int i = 1; i <= columnCount; i++) {
        String column = meta.getColumnLabel(i);
        Object value = resultSet.getObject(i);
        row.set(column, objectMapper.valueToTree(value));
      }
      rows.add(row);
      rowCount++;
    }
    ObjectNode result = objectMapper.createObjectNode();
    result.set("columns", columns);
    result.set("rows", rows);
    result.put("rowCount", rowCount);
    return result;
  }
}

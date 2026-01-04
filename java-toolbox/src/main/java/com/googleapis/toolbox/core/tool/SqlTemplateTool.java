package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.googleapis.toolbox.config.ToolParameterDefinition;
import com.googleapis.toolbox.core.source.jdbc.JdbcSource;
import com.googleapis.toolbox.server.mcp.handlers.McpMethodException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SqlTemplateTool implements Tool {
  private static final Pattern WRITE_KEYWORDS = Pattern.compile(
      "\\b(insert|update|delete|drop|alter|create|truncate)\\b",
      Pattern.CASE_INSENSITIVE);
  private static final Pattern PLACEHOLDER = Pattern.compile(
      "'\\$\\{([A-Za-z0-9_]+)\\}'|'\\$([A-Za-z0-9_]+)'|\\$\\{([A-Za-z0-9_]+)\\}|\\$(\\w+)");

  private final String name;
  private final String description;
  private final String statement;
  private final List<ToolParameterDefinition> parameters;
  private final JdbcSource source;
  private final ObjectMapper objectMapper;

  public SqlTemplateTool(
      String name,
      String description,
      String statement,
      List<ToolParameterDefinition> parameters,
      JdbcSource source,
      ObjectMapper objectMapper) {
    this.name = name;
    this.description = description;
    this.statement = statement;
    this.parameters = parameters;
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
    String template = statement == null ? "" : statement.trim();
    if (template.isEmpty()) {
      throw new McpMethodException(-32602, "Invalid params: statement is required");
    }
    ParsedSql parsed = renderSql(template);
    String sql = parsed.sql();
    String normalized = sql.toLowerCase(Locale.ROOT);
    if (!normalized.startsWith("select")) {
      throw new McpMethodException(-32602, "Only SELECT queries are allowed");
    }
    int semicolon = sql.indexOf(';');
    if (semicolon >= 0) {
      String after = sql.substring(semicolon + 1);
      if (!after.isBlank()) {
        throw new McpMethodException(-32602, "Multiple statements are not allowed");
      }
      sql = sql.substring(0, semicolon).trim();
    }
    String scanTarget = sql.replaceAll("'[^']*'", " ").replaceAll("\"[^\"]*\"", " ");
    if (WRITE_KEYWORDS.matcher(scanTarget).find()) {
      throw new McpMethodException(-32602, "Write operations are not allowed");
    }

    try (Connection connection = source.openConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setMaxRows(source.getMaxRows());
      statement.setQueryTimeout(source.getQueryTimeoutSeconds());
      bindParameters(statement, arguments, parsed.parameterOrder());
      try (ResultSet resultSet = statement.executeQuery()) {
        return toResult(resultSet);
      }
    } catch (McpMethodException ex) {
      throw ex;
    } catch (Exception ex) {
      throw new McpMethodException(-32603, "Query failed: " + ex.getMessage());
    }
  }

  @Override
  public JsonNode getInputSchema() {
    ObjectNode schema = JsonNodeFactory.instance.objectNode();
    schema.put("type", "object");
    ObjectNode properties = schema.putObject("properties");
    ArrayNode required = schema.putArray("required");
    if (parameters == null || parameters.isEmpty()) {
      return schema;
    }
    for (ToolParameterDefinition parameter : parameters) {
      if (parameter == null || parameter.getName() == null || parameter.getName().isBlank()) {
        continue;
      }
      ObjectNode property = properties.putObject(parameter.getName());
      property.put("type", toSchemaType(parameter.getType()));
      if (parameter.getDescription() != null && !parameter.getDescription().isBlank()) {
        property.put("description", parameter.getDescription());
      }
      required.add(parameter.getName());
    }
    return schema;
  }

  private void bindParameters(
      PreparedStatement statement,
      JsonNode arguments,
      List<String> parameterOrder) throws Exception {
    if (parameterOrder == null || parameterOrder.isEmpty()) {
      return;
    }
    if (arguments == null || !arguments.isObject()) {
      throw new McpMethodException(-32602, "Invalid params: arguments required");
    }
    for (int i = 0; i < parameterOrder.size(); i++) {
      String name = parameterOrder.get(i);
      if (name == null || name.isBlank()) {
        throw new McpMethodException(-32602, "Invalid params: parameter name missing");
      }
      JsonNode value = arguments.get(name);
      if (value == null || value.isNull()) {
        throw new McpMethodException(-32602, "Invalid params: missing " + name);
      }
      statement.setObject(i + 1, toJdbcValue(value));
    }
  }

  private ParsedSql renderSql(String template) {
    if (parameters == null || parameters.isEmpty()) {
      return new ParsedSql(template, List.of());
    }
    List<String> definedNames = new ArrayList<>();
    for (ToolParameterDefinition parameter : parameters) {
      if (parameter == null || parameter.getName() == null || parameter.getName().isBlank()) {
        continue;
      }
      definedNames.add(parameter.getName());
    }
    if (definedNames.isEmpty()) {
      return new ParsedSql(template, List.of());
    }
    Matcher matcher = PLACEHOLDER.matcher(template);
    StringBuffer buffer = new StringBuffer();
    List<String> orderedParams = new ArrayList<>();
    while (matcher.find()) {
      String rawName = extractPlaceholderName(matcher);
      String resolved = resolveParameterName(rawName, definedNames);
      if (resolved == null) {
        throw new McpMethodException(-32602, "Invalid params: unknown parameter " + rawName);
      }
      orderedParams.add(resolved);
      matcher.appendReplacement(buffer, "?");
    }
    matcher.appendTail(buffer);
    return new ParsedSql(buffer.toString(), orderedParams);
  }

  private String extractPlaceholderName(Matcher matcher) {
    for (int i = 1; i <= 4; i++) {
      String value = matcher.group(i);
      if (value != null) {
        return value;
      }
    }
    return null;
  }

  private String resolveParameterName(String rawName, List<String> definedNames) {
    if (rawName == null || rawName.isBlank()) {
      return null;
    }
    if (rawName.chars().allMatch(Character::isDigit)) {
      int index = Integer.parseInt(rawName) - 1;
      if (index < 0 || index >= definedNames.size()) {
        return null;
      }
      return definedNames.get(index);
    }
    if (definedNames.contains(rawName)) {
      return rawName;
    }
    return null;
  }

  private Object toJdbcValue(JsonNode value) {
    if (value.isNull()) {
      return null;
    }
    if (value.isNumber()) {
      return value.numberValue();
    }
    if (value.isBoolean()) {
      return value.booleanValue();
    }
    return value.asText();
  }

  private String toSchemaType(String type) {
    if (type == null || type.isBlank()) {
      return "string";
    }
    String normalized = type.trim().toLowerCase(Locale.ROOT);
    return switch (normalized) {
      case "string", "number", "integer", "boolean", "object", "array" -> normalized;
      default -> "string";
    };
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

  private static final class ParsedSql {
    private final String sql;
    private final List<String> parameterOrder;

    private ParsedSql(String sql, List<String> parameterOrder) {
      this.sql = sql;
      this.parameterOrder = parameterOrder;
    }

    private String sql() {
      return sql;
    }

    private List<String> parameterOrder() {
      return parameterOrder;
    }
  }
}

package com.googleapis.toolbox.config;

public class ToolDefinition {
  private String name;
  private String type;
  private String kind;
  private String source;
  private String description;
  private String statement;
  private java.util.List<ToolParameterDefinition> parameters;
  private java.util.Map<String, Object> config;

  public ToolDefinition() {
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getKind() {
    return kind;
  }

  public void setKind(String kind) {
    this.kind = kind;
  }

  public String getSource() {
    return source;
  }

  public void setSource(String source) {
    this.source = source;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getStatement() {
    return statement;
  }

  public void setStatement(String statement) {
    this.statement = statement;
  }

  public java.util.List<ToolParameterDefinition> getParameters() {
    return parameters;
  }

  public void setParameters(java.util.List<ToolParameterDefinition> parameters) {
    this.parameters = parameters;
  }

  public java.util.Map<String, Object> getConfig() {
    return config;
  }

  public void setConfig(java.util.Map<String, Object> config) {
    this.config = config;
  }
}

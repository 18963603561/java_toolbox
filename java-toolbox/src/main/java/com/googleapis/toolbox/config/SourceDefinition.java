package com.googleapis.toolbox.config;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import java.util.LinkedHashMap;
import java.util.Map;

public class SourceDefinition {
  private String name;
  private String type;
  private String kind;
  private Map<String, Object> config;
  private final Map<String, Object> extras = new LinkedHashMap<>();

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

  public Map<String, Object> getConfig() {
    return config;
  }

  public void setConfig(Map<String, Object> config) {
    this.config = config;
  }

  public Map<String, Object> getExtras() {
    return extras;
  }

  @JsonAnySetter
  public void addExtra(String key, Object value) {
    if ("name".equals(key) || "type".equals(key) || "kind".equals(key) || "config".equals(key)) {
      return;
    }
    extras.put(key, value);
  }
}

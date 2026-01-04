package com.googleapis.toolbox.server.mcp.v20250618;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.HashMap;
import java.util.Map;

public class McpCapabilities {
  private Map<String, JsonNode> values = new HashMap<>();

  public McpCapabilities() {
  }

  @JsonAnyGetter
  public Map<String, JsonNode> any() {
    return values;
  }

  @JsonAnySetter
  public void put(String key, JsonNode value) {
    values.put(key, value);
  }

  @JsonIgnore
  public Map<String, JsonNode> getValues() {
    return values;
  }

  public void setValues(Map<String, JsonNode> values) {
    this.values = values;
  }
}

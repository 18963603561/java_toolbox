package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.JsonNode;

public interface Tool {
  String getName();

  String getDescription();

  JsonNode invoke(JsonNode arguments);

  default JsonNode getInputSchema() {
    return null;
  }

  default boolean isAuthorized(String principal) {
    return true;
  }
}

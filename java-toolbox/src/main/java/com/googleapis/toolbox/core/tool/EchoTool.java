package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import org.springframework.stereotype.Component;

@Component
public class EchoTool implements Tool {
  @Override
  public String getName() {
    return "echo";
  }

  @Override
  public String getDescription() {
    return "Echo input";
  }

  @Override
  public JsonNode invoke(JsonNode arguments) {
    if (arguments != null && arguments.has("text")) {
      return JsonNodeFactory.instance.textNode(arguments.get("text").asText());
    }
    if (arguments == null) {
      return JsonNodeFactory.instance.textNode("null");
    }
    return JsonNodeFactory.instance.textNode(arguments.toString());
  }

  @Override
  public JsonNode getInputSchema() {
    return JsonNodeFactory.instance.objectNode()
        .put("type", "object")
        .set("properties", JsonNodeFactory.instance.objectNode()
            .set("text", JsonNodeFactory.instance.objectNode()
                .put("type", "string")
                .put("description", "Text to echo")));
  }
}

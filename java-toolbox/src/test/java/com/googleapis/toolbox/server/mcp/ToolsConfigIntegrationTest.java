package com.googleapis.toolbox.server.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcRequest;
import com.googleapis.toolbox.server.mcp.protocol.JsonRpcResponse;
import com.googleapis.toolbox.config.EnvProvider;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "toolbox.toolsFile=classpath:tools-test.yaml")
class ToolsConfigIntegrationTest {
  @Autowired
  private McpRequestHandler requestHandler;

  @Autowired
  private ObjectMapper objectMapper;

  @Test
  void toolsListIncludesVersionTool() {
    JsonRpcRequest request = new JsonRpcRequest();
    request.setJsonrpc("2.0");
    request.setId(objectMapper.getNodeFactory().numberNode(1));
    request.setMethod("tools/list");
    request.setParams(objectMapper.createObjectNode());

    JsonRpcResponse response = requestHandler.handle(request);
    ObjectNode result = (ObjectNode) response.getResult();
    boolean hasVersion = result.withArray("tools").findValuesAsText("name").contains("version");
    assertTrue(hasVersion, "tools/list should include version tool from tools-test.yaml");
    String description = "";
    for (JsonNode toolNode : result.withArray("tools")) {
      if ("version".equals(toolNode.path("name").asText())) {
        description = toolNode.path("description").asText();
        break;
      }
    }
    assertEquals("token=from-env", description);
  }

  @TestConfiguration
  static class EnvTestConfig {
    @Bean
    @Primary
    EnvProvider envProvider() {
      return () -> Map.of("TOKEN", "from-env");
    }
  }
}

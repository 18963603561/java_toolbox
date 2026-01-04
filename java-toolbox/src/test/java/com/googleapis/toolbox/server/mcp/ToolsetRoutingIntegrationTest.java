package com.googleapis.toolbox.server.mcp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "toolbox.toolsFile=classpath:tools-test-toolsets.yaml")
@AutoConfigureMockMvc
class ToolsetRoutingIntegrationTest {
  @Autowired
  private MockMvc mockMvc;

  @Test
  void defaultToolsetIncludesEcho() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 1,
          "method": "tools/list",
          "params": {}
        }
        """;

    mockMvc.perform(post("/mcp/default")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.result.tools[?(@.name=='echo')]").isNotEmpty());
  }

  @Test
  void otherToolsetIncludesVersionAndExcludesEcho() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 2,
          "method": "tools/list",
          "params": {}
        }
        """;

    mockMvc.perform(post("/mcp/other")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.result.tools[?(@.name=='version')]").isNotEmpty())
        .andExpect(jsonPath("$.result.tools[?(@.name=='echo')]").isEmpty());
  }
}

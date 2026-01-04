package com.googleapis.toolbox.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
    "toolbox.auth.enabled=true",
    "toolbox.auth.required=true",
    "toolbox.auth.apiKey=secret"
})
@AutoConfigureMockMvc
class AuthFilterTest {
  @Autowired
  private MockMvc mockMvc;

  @Test
  void missingApiKeyReturnsUnauthorized() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 1,
          "method": "tools/list",
          "params": {}
        }
        """;

    mockMvc.perform(post("/mcp")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void validApiKeyAllowsRequest() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 1,
          "method": "tools/list",
          "params": {}
        }
        """;

    mockMvc.perform(post("/mcp")
            .contentType(MediaType.APPLICATION_JSON)
            .header("X-API-Key", "secret")
            .content(body))
        .andExpect(status().isOk());
  }
}

package com.googleapis.toolbox.server.mcp;

import com.googleapis.toolbox.server.mcp.sse.McpSseSessionManager;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class McpControllerTest {
  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private McpSseSessionManager sessionManager;

  private static final class RecordingEmitter extends SseEmitter {
    private volatile boolean messageSent;

    private RecordingEmitter() {
      super(0L);
    }

    @Override
    public void send(SseEmitter.SseEventBuilder builder) throws IOException {
      this.messageSent = true;
    }

    private boolean isMessageSent() {
      return messageSent;
    }
  }

  @Test
  void initializeReturnsProtocolVersion() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 1,
          "method": "initialize",
          "params": {}
        }
        """;

    mockMvc.perform(post("/mcp")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.jsonrpc").value("2.0"))
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.result.protocolVersion").value("2025-06-18"));
  }

  @Test
  void invalidHeaderReturnsError() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 1,
          "method": "initialize",
          "params": {}
        }
        """;

    mockMvc.perform(post("/mcp")
            .contentType(MediaType.APPLICATION_JSON)
            .header("MCP-Protocol-Version", "2099-01-01")
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.jsonrpc").value("2.0"))
        .andExpect(jsonPath("$.id").value(1))
        .andExpect(jsonPath("$.error.code").value(-32600));
  }

  @Test
  void initializeWithParamsReturnsServerInfo() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 2,
          "method": "initialize",
          "params": {
            "protocolVersion": "2025-06-18",
            "clientInfo": {
              "name": "test-client",
              "version": "0.0.1"
            },
            "capabilities": {
              "example": {
                "enabled": true
              }
            }
          }
        }
        """;

    mockMvc.perform(post("/mcp")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.jsonrpc").value("2.0"))
        .andExpect(jsonPath("$.id").value(2))
        .andExpect(jsonPath("$.result.protocolVersion").value("2025-06-18"))
        .andExpect(jsonPath("$.result.serverInfo.name").value("java-toolbox"))
        .andExpect(jsonPath("$.result.serverInfo.version").value("0.1.0"));
  }

  @Test
  void toolsListReturnsDemoTool() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 3,
          "method": "tools/list",
          "params": {}
        }
        """;

    mockMvc.perform(post("/mcp")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.result.tools").isArray())
        .andExpect(jsonPath("$.result.tools.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
        .andExpect(jsonPath("$.result.tools[?(@.name=='echo')]").isNotEmpty());
  }

  @Test
  void toolsListWithToolsetNameReturnsTools() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 6,
          "method": "tools/list",
          "params": {}
        }
        """;

    mockMvc.perform(post("/mcp/default")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.result.tools").isArray())
        .andExpect(jsonPath("$.result.tools.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
  }

  @Test
  void toolsCallEchoReturnsTextContent() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 4,
          "method": "tools/call",
          "params": {
            "name": "echo",
            "arguments": {
              "text": "hello"
            }
          }
        }
        """;

    mockMvc.perform(post("/mcp")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.result.content[0].type").value("text"))
        .andExpect(jsonPath("$.result.content[0].text").value("hello"));
  }

  @Test
  void toolsCallUnknownToolReturnsError() throws Exception {
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 5,
          "method": "tools/call",
          "params": {
            "name": "unknown",
            "arguments": {
              "text": "hello"
            }
          }
        }
        """;

    mockMvc.perform(post("/mcp")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.error.code").value(-32601));
  }

  @Test
  void sseEndpointReturnsEventStream() throws Exception {
    mockMvc.perform(get("/mcp/sse"))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("event:endpoint")));
  }

  @Test
  void sessionHeaderTriggersSseMessage() throws Exception {
    RecordingEmitter emitter = new RecordingEmitter();
    String sessionId = sessionManager.createSession(emitter);
    String body = """
        {
          "jsonrpc": "2.0",
          "id": 7,
          "method": "tools/list",
          "params": {}
        }
        """;

    mockMvc.perform(post("/mcp")
            .contentType(MediaType.APPLICATION_JSON)
            .header("Mcp-Session-Id", sessionId)
            .content(body))
        .andExpect(status().isOk());

    assertTrue(emitter.isMessageSent());
    emitter.complete();
  }

  @Test
  void batchRequestReturnsInvalidRequestError() throws Exception {
    mockMvc.perform(post("/mcp")
            .contentType(MediaType.APPLICATION_JSON)
            .content("[]"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.error.code").value(-32600));
  }
}

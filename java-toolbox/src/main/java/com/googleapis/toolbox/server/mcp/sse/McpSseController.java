package com.googleapis.toolbox.server.mcp.sse;

import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
public class McpSseController {
  private final McpSseSessionManager sessionManager;

  public McpSseController(McpSseSessionManager sessionManager) {
    this.sessionManager = sessionManager;
  }

  @GetMapping(path = "/mcp/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public SseEmitter sse() {
    SseEmitter emitter = new SseEmitter(0L);
    String sessionId = sessionManager.createSession(emitter);
    try {
      emitter.send(SseEmitter.event()
          .name("endpoint")
          .data("/mcp?sessionId=" + sessionId));
    } catch (IOException ex) {
      emitter.completeWithError(ex);
    }
    return emitter;
  }
}

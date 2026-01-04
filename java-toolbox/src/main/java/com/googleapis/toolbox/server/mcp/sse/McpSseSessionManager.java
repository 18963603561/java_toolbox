package com.googleapis.toolbox.server.mcp.sse;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Component
public class McpSseSessionManager {
  private final ConcurrentHashMap<String, SseEmitter> sessions = new ConcurrentHashMap<>();

  public String createSession(SseEmitter emitter) {
    String sessionId = UUID.randomUUID().toString();
    sessions.put(sessionId, emitter);

    emitter.onCompletion(() -> sessions.remove(sessionId));
    emitter.onTimeout(() -> sessions.remove(sessionId));
    emitter.onError(ex -> sessions.remove(sessionId));

    return sessionId;
  }

  public boolean hasSession(String sessionId) {
    return sessions.containsKey(sessionId);
  }

  public void sendMessage(String sessionId, String json) {
    SseEmitter emitter = sessions.get(sessionId);
    if (emitter == null) {
      return;
    }
    try {
      emitter.send(SseEmitter.event().name("message").data(json));
    } catch (IOException | IllegalStateException ex) {
      sessions.remove(sessionId);
      emitter.completeWithError(ex);
    }
  }
}

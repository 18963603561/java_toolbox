package com.googleapis.toolbox.telemetry;

public interface TelemetryService {
  void recordRequest(
      String method,
      String version,
      String toolset,
      String transport,
      String outcome,
      long durationMs);
}

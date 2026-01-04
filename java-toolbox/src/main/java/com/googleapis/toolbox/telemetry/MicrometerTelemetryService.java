package com.googleapis.toolbox.telemetry;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import io.micrometer.core.instrument.Timer;
import java.time.Duration;
import org.springframework.stereotype.Component;

@Component
public class MicrometerTelemetryService implements TelemetryService {
  private static final String REQUEST_COUNTER = "toolbox_mcp_requests_total";
  private static final String REQUEST_TIMER = "toolbox_mcp_request_duration";

  private final MeterRegistry meterRegistry;

  public MicrometerTelemetryService(MeterRegistry meterRegistry) {
    this.meterRegistry = meterRegistry;
  }

  @Override
  public void recordRequest(
      String method,
      String version,
      String toolset,
      String transport,
      String outcome,
      long durationMs) {
    Tags tags = Tags.of(
        "method", normalize(method),
        "version", normalize(version),
        "toolset", normalize(toolset),
        "transport", normalize(transport),
        "outcome", normalize(outcome));

    Counter.builder(REQUEST_COUNTER)
        .tags(tags)
        .register(meterRegistry)
        .increment();

    Timer.builder(REQUEST_TIMER)
        .tags(tags)
        .register(meterRegistry)
        .record(Duration.ofMillis(Math.max(0, durationMs)));
  }

  private String normalize(String value) {
    if (value == null || value.isBlank()) {
      return "unspecified";
    }
    return value;
  }
}

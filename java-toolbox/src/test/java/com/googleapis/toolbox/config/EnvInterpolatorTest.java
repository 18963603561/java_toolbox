package com.googleapis.toolbox.config;

import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnvInterpolatorTest {
  private final EnvInterpolator interpolator = new EnvInterpolator();

  @Test
  void returnsInputWhenNoVariables() {
    assertEquals("plain", interpolator.interpolate("plain", Map.of("TOKEN", "x")));
  }

  @Test
  void replacesSingleVariable() {
    assertEquals("token=abc", interpolator.interpolate("token=${TOKEN}", Map.of("TOKEN", "abc")));
  }

  @Test
  void usesDefaultWhenMissing() {
    assertEquals("token=default", interpolator.interpolate("token=${TOKEN:default}", Map.of()));
  }

  @Test
  void supportsMultipleVariables() {
    String value = interpolator.interpolate("${A}-${B:two}", Map.of("A", "one"));
    assertEquals("one-two", value);
  }

  @Test
  void throwsWhenMissingWithoutDefault() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
        () -> interpolator.interpolate("token=${TOKEN}", Map.of()));
    assertEquals("Missing environment variable: TOKEN", ex.getMessage());
  }

  @Test
  void usesEmptyValueWhenProvided() {
    assertEquals("empty=", interpolator.interpolate("empty=${EMPTY:default}", Map.of("EMPTY", "")));
  }
}

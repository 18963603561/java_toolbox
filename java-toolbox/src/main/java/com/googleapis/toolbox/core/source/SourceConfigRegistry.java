package com.googleapis.toolbox.core.source;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class SourceConfigRegistry {
  private final Map<String, SourceConfigFactory> factories = new HashMap<>();

  public SourceConfigRegistry(List<SourceConfigFactory> factories) {
    if (factories == null) {
      return;
    }
    for (SourceConfigFactory factory : factories) {
      if (factory == null || factory.kinds() == null) {
        continue;
      }
      for (String kind : factory.kinds()) {
        if (kind == null || kind.isBlank()) {
          continue;
        }
        String key = kind.trim().toLowerCase(Locale.ROOT);
        if (this.factories.containsKey(key)) {
          throw new IllegalStateException("Duplicate source config factory for kind: " + key);
        }
        this.factories.put(key, factory);
      }
    }
  }

  public SourceConfigFactory getFactory(String kind) {
    if (kind == null) {
      return null;
    }
    return factories.get(kind.trim().toLowerCase(Locale.ROOT));
  }

  public Set<String> kinds() {
    return factories.keySet();
  }
}

package com.googleapis.toolbox.core.source;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class DefaultSourceRegistry implements SourceRegistry {
  private final Map<String, Map<String, Source>> toolsets = new ConcurrentHashMap<>();

  @Override
  public Optional<Source> getSource(String toolsetName, String name) {
    Map<String, Source> sources = toolsets.get(normalizeToolset(toolsetName));
    if (sources == null) {
      return Optional.empty();
    }
    return Optional.ofNullable(sources.get(name));
  }

  @Override
  public List<Source> listSources(String toolsetName) {
    Map<String, Source> sources = toolsets.get(normalizeToolset(toolsetName));
    if (sources == null) {
      return List.of();
    }
    return new ArrayList<>(sources.values());
  }

  @Override
  public void register(String toolsetName, Source source) {
    if (source == null || source.name() == null || source.name().isBlank()) {
      return;
    }
    toolsets.computeIfAbsent(normalizeToolset(toolsetName), key -> new ConcurrentHashMap<>())
        .put(source.name(), source);
  }

  private String normalizeToolset(String toolsetName) {
    if (toolsetName == null || toolsetName.isBlank()) {
      return "default";
    }
    return toolsetName;
  }
}

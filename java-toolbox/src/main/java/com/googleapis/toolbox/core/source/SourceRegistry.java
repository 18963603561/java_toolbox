package com.googleapis.toolbox.core.source;

import java.util.List;
import java.util.Optional;

public interface SourceRegistry {
  Optional<Source> getSource(String toolsetName, String name);

  List<Source> listSources(String toolsetName);

  void register(String toolsetName, Source source);
}

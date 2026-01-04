package com.googleapis.toolbox.core.source;

import com.googleapis.toolbox.config.SourceDefinition;
import java.util.Set;

public interface SourceConfigFactory {
  Set<String> kinds();

  SourceConfig create(String name, String kind, SourceDefinition definition);
}

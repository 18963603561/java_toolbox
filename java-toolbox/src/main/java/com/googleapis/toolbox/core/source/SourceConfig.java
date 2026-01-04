package com.googleapis.toolbox.core.source;

public interface SourceConfig {
  String name();

  String kind();

  Source initialize();
}

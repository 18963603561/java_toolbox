package com.googleapis.toolbox.config;

import java.util.Map;

public interface EnvProvider {
  Map<String, String> getEnv();
}

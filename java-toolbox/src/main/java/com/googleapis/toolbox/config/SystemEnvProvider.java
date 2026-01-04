package com.googleapis.toolbox.config;

import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class SystemEnvProvider implements EnvProvider {
  @Override
  public Map<String, String> getEnv() {
    return System.getenv();
  }
}

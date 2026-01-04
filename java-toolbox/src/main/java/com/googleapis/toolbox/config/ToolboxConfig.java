package com.googleapis.toolbox.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "toolbox")
public class ToolboxConfig {
  private String toolsFile = "./tools.yaml";

  public String getToolsFile() {
    return toolsFile;
  }

  public void setToolsFile(String toolsFile) {
    this.toolsFile = toolsFile;
  }
}

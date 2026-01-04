package com.googleapis.toolbox.core.tool;

import java.util.regex.Pattern;

public final class ToolNameValidator {
  private static final Pattern VALID_NAME = Pattern.compile("^[a-zA-Z0-9_-]*$");

  private ToolNameValidator() {
  }

  public static void validateToolsetName(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalStateException("Toolset name is required");
    }
    if (!VALID_NAME.matcher(name).matches()) {
      throw new IllegalStateException("Invalid toolset name: " + name);
    }
  }

  public static void validateToolName(String toolsetName, String toolName) {
    if (toolName == null || toolName.isBlank()) {
      throw new IllegalStateException("Tool name is required for toolset " + toolsetName);
    }
    if (!VALID_NAME.matcher(toolName).matches()) {
      throw new IllegalStateException(
          "Invalid tool name in toolset " + toolsetName + ": " + toolName);
    }
  }
}

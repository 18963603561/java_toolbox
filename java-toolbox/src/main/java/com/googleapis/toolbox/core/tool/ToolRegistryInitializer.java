package com.googleapis.toolbox.core.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.googleapis.toolbox.config.SourceDefinition;
import com.googleapis.toolbox.config.ToolDefinition;
import com.googleapis.toolbox.config.ToolsetDefinition;
import com.googleapis.toolbox.config.ToolsConfigLoader;
import com.googleapis.toolbox.core.source.SourceConfig;
import com.googleapis.toolbox.core.source.SourceConfigFactory;
import com.googleapis.toolbox.core.source.SourceConfigRegistry;
import com.googleapis.toolbox.core.source.SourceRegistry;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ToolRegistryInitializer implements ApplicationRunner {
  private final ToolsConfigLoader toolsConfigLoader;
  private final DefaultToolRegistry registry;
  private final SourceRegistry sourceRegistry;
  private final ObjectMapper objectMapper;
  private final SourceConfigRegistry sourceConfigRegistry;
  private final ToolConfigRegistry toolConfigRegistry;

  public ToolRegistryInitializer(
      ToolsConfigLoader toolsConfigLoader,
      DefaultToolRegistry registry,
      SourceRegistry sourceRegistry,
      ObjectMapper objectMapper,
      SourceConfigRegistry sourceConfigRegistry,
      ToolConfigRegistry toolConfigRegistry) {
    this.toolsConfigLoader = toolsConfigLoader;
    this.registry = registry;
    this.sourceRegistry = sourceRegistry;
    this.objectMapper = objectMapper;
    this.sourceConfigRegistry = sourceConfigRegistry;
    this.toolConfigRegistry = toolConfigRegistry;
  }

  @Override
  public void run(ApplicationArguments args) {
    Map<String, ToolsetDefinition> toolsets = toolsConfigLoader.loadToolsets();
    for (Map.Entry<String, ToolsetDefinition> entry : toolsets.entrySet()) {
      String toolsetName = entry.getKey();
      ToolsetDefinition toolset = entry.getValue();
      if (toolset == null) {
        continue;
      }
      ToolNameValidator.validateToolsetName(toolsetName);
      if (toolset.getName() != null
          && !toolset.getName().isBlank()
          && !toolsetName.equals(toolset.getName())) {
        throw new IllegalStateException(
            "Toolset name mismatch: " + toolsetName + " != " + toolset.getName());
      }
      registerSources(toolsetName, toolset.getSources());
      registerSources(toolsetName, toolset.getConnectors());
      registerTools(toolsetName, toolset.getTools());
    }
  }

  private void registerSources(String toolsetName, List<SourceDefinition> sources) {
    if (sources == null) {
      return;
    }
    for (SourceDefinition definition : sources) {
      if (definition == null || definition.getName() == null || definition.getName().isBlank()) {
        continue;
      }
      String type = firstNonBlank(definition.getType(), definition.getKind());
      if (type == null || type.isBlank()) {
        continue;
      }
      SourceConfigFactory factory = sourceConfigRegistry.getFactory(type);
      if (factory == null) {
        continue;
      }
      SourceConfig config = factory.create(definition.getName(), type, definition);
      sourceRegistry.register(toolsetName, config.initialize());
    }
  }

  private void registerTools(String toolsetName, List<ToolDefinition> definitions) {
    if (definitions == null) {
      return;
    }
    Set<String> seen = new HashSet<>();
    for (ToolDefinition definition : definitions) {
      if (definition == null || definition.getName() == null || definition.getName().isBlank()) {
        continue;
      }
      ToolNameValidator.validateToolName(toolsetName, definition.getName());
      if (!seen.add(definition.getName())) {
        throw new IllegalStateException(
            "Duplicate tool name in toolset " + toolsetName + ": " + definition.getName());
      }
      if (registry.get(toolsetName, definition.getName()).isPresent()) {
        continue;
      }
      String type = firstNonBlank(definition.getType(), definition.getKind());
      ToolConfig config = resolveToolConfig(type, definition);
      Tool tool = config.initialize(toolsetName, sourceRegistry, objectMapper);
      registry.register(toolsetName, tool);
    }
  }

  private ToolConfig resolveToolConfig(String type, ToolDefinition definition) {
    String resolved = type == null ? "" : type.trim();
    if (resolved.isBlank() && "echo".equals(definition.getName())) {
      return new EchoToolConfig(definition.getName());
    }
    ToolConfigFactory factory = toolConfigRegistry.getFactory(resolved);
    if (factory == null) {
      String description = definition.getDescription();
      if (description == null || description.isBlank()) {
        description = definition.getName() + " tool";
      }
      return new StaticTextToolConfig(
          definition.getName(),
          description,
          definition.getName() + " ok");
    }
    return factory.create(definition);
  }

  private String firstNonBlank(String primary, String fallback) {
    if (primary != null && !primary.isBlank()) {
      return primary;
    }
    return fallback;
  }
}

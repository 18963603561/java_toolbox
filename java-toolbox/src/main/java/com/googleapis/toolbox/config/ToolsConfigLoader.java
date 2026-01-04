package com.googleapis.toolbox.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

@Component
public class ToolsConfigLoader {
  private static final Logger logger = LoggerFactory.getLogger(ToolsConfigLoader.class);

  private final ToolboxConfig config;
  private final ObjectMapper yamlMapper;
  private final ResourceLoader resourceLoader;
  private final EnvInterpolator envInterpolator;
  private final EnvProvider envProvider;

  public ToolsConfigLoader(
      ToolboxConfig config,
      ResourceLoader resourceLoader,
      EnvInterpolator envInterpolator,
      EnvProvider envProvider) {
    this.config = config;
    this.resourceLoader = resourceLoader;
    this.envInterpolator = envInterpolator;
    this.envProvider = envProvider;
    this.yamlMapper = new ObjectMapper(new YAMLFactory());
  }

  public List<ToolDefinition> loadTools() {
    ToolboxConfigSchema schema = loadSchema();
    if (schema == null || schema.getTools() == null) {
      return Collections.emptyList();
    }
    return schema.getTools();
  }

  public Map<String, ToolsetDefinition> loadToolsets() {
    ToolboxConfigSchema schema = loadSchema();
    if (schema == null) {
      return Collections.emptyMap();
    }
    Map<String, ToolsetDefinition> toolsets = resolveToolsets(schema);
    if ((schema.getToolsets() == null || schema.getToolsets().isEmpty())
        && (schema.getToolsetRefs() == null || schema.getToolsetRefs().isEmpty())
        && schema.getTools() != null
        && !schema.getTools().isEmpty()) {
      ToolsetDefinition defaultToolset = toolsets.computeIfAbsent("default", key -> new ToolsetDefinition());
      if (defaultToolset.getName() == null || defaultToolset.getName().isBlank()) {
        defaultToolset.setName("default");
      }
      List<ToolDefinition> tools = defaultToolset.getTools();
      if (tools == null) {
        defaultToolset.setTools(new ArrayList<>(schema.getTools()));
      } else {
        tools.addAll(schema.getTools());
      }
    }
    if (schema.getSources() != null && !schema.getSources().isEmpty()) {
      for (ToolsetDefinition toolset : toolsets.values()) {
        if (toolset.getSources() == null || toolset.getSources().isEmpty()) {
          toolset.setSources(new ArrayList<>(schema.getSources()));
        }
      }
    }
    return toolsets;
  }

  public ToolboxConfigSchema loadSchema() {
    String path = config.getToolsFile();
    if (path == null || path.isBlank()) {
      return new ToolboxConfigSchema();
    }
    Resource resource = resolveResource(path);
    if (resource == null || !resource.exists()) {
      logger.debug("tools.yaml not found at {}", path);
      return new ToolboxConfigSchema();
    }
    try (InputStream input = resource.getInputStream()) {
      JsonNode root = yamlMapper.readTree(input);
      ToolboxConfigSchema schema = parseSchema(root);
      interpolateSchema(schema);
      return schema;
    } catch (IOException ex) {
      throw new IllegalStateException("Failed to load tools.yaml at " + path, ex);
    }
  }

  private Resource resolveResource(String path) {
    if (path.startsWith("classpath:") || path.startsWith("file:")) {
      return resourceLoader.getResource(path);
    }
    return new FileSystemResource(path);
  }

  private void interpolateSchema(ToolboxConfigSchema schema) {
    Map<String, String> env = envProvider.getEnv();
    if (schema.getTools() != null) {
      for (ToolDefinition tool : schema.getTools()) {
        interpolateTool(tool, env);
      }
    }
    if (schema.getToolsByName() != null && !schema.getToolsByName().isEmpty()) {
      Map<String, ToolDefinition> remapped = new LinkedHashMap<>();
      for (Map.Entry<String, ToolDefinition> entry : schema.getToolsByName().entrySet()) {
        ToolDefinition tool = entry.getValue();
        if (tool == null) {
          continue;
        }
        interpolateTool(tool, env);
        remapped.put(tool.getName(), tool);
      }
      schema.setToolsByName(remapped);
    }
    if (schema.getSources() != null) {
      for (SourceDefinition source : schema.getSources()) {
        interpolateSource(source, env);
      }
    }
    if (schema.getSourcesByName() != null && !schema.getSourcesByName().isEmpty()) {
      Map<String, SourceDefinition> remapped = new LinkedHashMap<>();
      for (Map.Entry<String, SourceDefinition> entry : schema.getSourcesByName().entrySet()) {
        SourceDefinition source = entry.getValue();
        if (source == null) {
          continue;
        }
        interpolateSource(source, env);
        remapped.put(source.getName(), source);
      }
      schema.setSourcesByName(remapped);
    }
    if (schema.getToolsetRefs() != null) {
      Map<String, List<String>> remapped = new LinkedHashMap<>();
      for (Map.Entry<String, List<String>> entry : schema.getToolsetRefs().entrySet()) {
        String key = envInterpolator.interpolate(entry.getKey(), env);
        List<String> refs = new ArrayList<>();
        if (entry.getValue() != null) {
          for (String ref : entry.getValue()) {
            refs.add(envInterpolator.interpolate(ref, env));
          }
        }
        remapped.put(key, refs);
      }
      schema.setToolsetRefs(remapped);
    }
    if (schema.getToolsets() != null) {
      Map<String, ToolsetDefinition> interpolated = new LinkedHashMap<>();
      for (Map.Entry<String, ToolsetDefinition> entry : schema.getToolsets().entrySet()) {
        String key = envInterpolator.interpolate(entry.getKey(), env);
        ToolsetDefinition toolset = entry.getValue() == null ? new ToolsetDefinition() : entry.getValue();
        String name = toolset.getName();
        if (name == null || name.isBlank()) {
          toolset.setName(key);
        } else {
          toolset.setName(envInterpolator.interpolate(name, env));
        }
        if (toolset.getTools() != null) {
          for (ToolDefinition tool : toolset.getTools()) {
            interpolateTool(tool, env);
          }
        }
        if (toolset.getSources() != null) {
          for (SourceDefinition source : toolset.getSources()) {
            interpolateSource(source, env);
          }
        }
        if (toolset.getConnectors() != null) {
          for (SourceDefinition connector : toolset.getConnectors()) {
            interpolateSource(connector, env);
          }
        }
        interpolated.put(key, toolset);
      }
      schema.setToolsets(interpolated);
    }
  }

  private void interpolateTool(ToolDefinition tool, Map<String, String> env) {
    if (tool == null) {
      return;
    }
    tool.setName(envInterpolator.interpolate(tool.getName(), env));
    tool.setType(envInterpolator.interpolate(tool.getType(), env));
    tool.setKind(envInterpolator.interpolate(tool.getKind(), env));
    tool.setSource(envInterpolator.interpolate(tool.getSource(), env));
    tool.setDescription(envInterpolator.interpolate(tool.getDescription(), env));
    tool.setStatement(envInterpolator.interpolate(tool.getStatement(), env));
    if (tool.getParameters() != null) {
      for (ToolParameterDefinition param : tool.getParameters()) {
        if (param == null) {
          continue;
        }
        param.setName(envInterpolator.interpolate(param.getName(), env));
        param.setType(envInterpolator.interpolate(param.getType(), env));
        param.setDescription(envInterpolator.interpolate(param.getDescription(), env));
      }
    }
    if (tool.getConfig() != null) {
      tool.setConfig(interpolateConfig(tool.getConfig(), env));
    }
  }

  private void interpolateSource(SourceDefinition source, Map<String, String> env) {
    if (source == null) {
      return;
    }
    source.setName(envInterpolator.interpolate(source.getName(), env));
    source.setType(envInterpolator.interpolate(source.getType(), env));
    source.setKind(envInterpolator.interpolate(source.getKind(), env));
    if (source.getConfig() != null) {
      source.setConfig(interpolateConfig(source.getConfig(), env));
    }
    if (source.getExtras() != null && !source.getExtras().isEmpty()) {
      Map<String, Object> interpolated = interpolateConfig(source.getExtras(), env);
      source.getExtras().clear();
      source.getExtras().putAll(interpolated);
    }
  }

  private ToolboxConfigSchema parseSchema(JsonNode root) {
    ToolboxConfigSchema schema = new ToolboxConfigSchema();
    if (root == null || root.isNull()) {
      return schema;
    }
    parseSources(root.get("sources"), schema);
    parseTools(root.get("tools"), schema);
    parseToolsets(root.get("toolsets"), schema);
    return schema;
  }

  private void parseTools(JsonNode toolsNode, ToolboxConfigSchema schema) {
    if (toolsNode == null || toolsNode.isNull()) {
      return;
    }
    List<ToolDefinition> tools = new ArrayList<>();
    Map<String, ToolDefinition> toolsByName = new LinkedHashMap<>();
    if (toolsNode.isArray()) {
      for (JsonNode item : toolsNode) {
        ToolDefinition tool = yamlMapper.convertValue(item, ToolDefinition.class);
        if (tool == null || tool.getName() == null || tool.getName().isBlank()) {
          continue;
        }
        tools.add(tool);
        toolsByName.put(tool.getName(), tool);
      }
    } else if (toolsNode.isObject()) {
      toolsNode.fields().forEachRemaining(entry -> {
        ToolDefinition tool = yamlMapper.convertValue(entry.getValue(), ToolDefinition.class);
        if (tool == null) {
          return;
        }
        if (tool.getName() == null || tool.getName().isBlank()) {
          tool.setName(entry.getKey());
        }
        tools.add(tool);
        toolsByName.put(tool.getName(), tool);
      });
    }
    schema.setTools(tools);
    schema.setToolsByName(toolsByName);
  }

  private void parseSources(JsonNode sourcesNode, ToolboxConfigSchema schema) {
    if (sourcesNode == null || sourcesNode.isNull()) {
      return;
    }
    List<SourceDefinition> sources = new ArrayList<>();
    Map<String, SourceDefinition> sourcesByName = new LinkedHashMap<>();
    if (sourcesNode.isArray()) {
      for (JsonNode item : sourcesNode) {
        SourceDefinition source = yamlMapper.convertValue(item, SourceDefinition.class);
        if (source == null || source.getName() == null || source.getName().isBlank()) {
          continue;
        }
        sources.add(source);
        sourcesByName.put(source.getName(), source);
      }
    } else if (sourcesNode.isObject()) {
      sourcesNode.fields().forEachRemaining(entry -> {
        SourceDefinition source = yamlMapper.convertValue(entry.getValue(), SourceDefinition.class);
        if (source == null) {
          return;
        }
        if (source.getName() == null || source.getName().isBlank()) {
          source.setName(entry.getKey());
        }
        sources.add(source);
        sourcesByName.put(source.getName(), source);
      });
    }
    schema.setSources(sources);
    schema.setSourcesByName(sourcesByName);
  }

  private void parseToolsets(JsonNode toolsetsNode, ToolboxConfigSchema schema) {
    if (toolsetsNode == null || toolsetsNode.isNull() || !toolsetsNode.isObject()) {
      return;
    }
    Map<String, ToolsetDefinition> toolsets = new LinkedHashMap<>();
    Map<String, List<String>> toolsetRefs = new LinkedHashMap<>();
    toolsetsNode.fields().forEachRemaining(entry -> {
      if (entry.getValue().isArray()) {
        List<String> refs = new ArrayList<>();
        for (JsonNode ref : entry.getValue()) {
          if (ref.isTextual()) {
            refs.add(ref.asText());
          }
        }
        toolsetRefs.put(entry.getKey(), refs);
      } else if (entry.getValue().isObject()) {
        ToolsetDefinition toolset = yamlMapper.convertValue(entry.getValue(), ToolsetDefinition.class);
        if (toolset.getName() == null || toolset.getName().isBlank()) {
          toolset.setName(entry.getKey());
        }
        toolsets.put(entry.getKey(), toolset);
      }
    });
    schema.setToolsets(toolsets);
    schema.setToolsetRefs(toolsetRefs);
  }

  private Map<String, ToolsetDefinition> resolveToolsets(ToolboxConfigSchema schema) {
    Map<String, ToolsetDefinition> toolsets = new LinkedHashMap<>();
    if (schema.getToolsets() != null) {
      toolsets.putAll(schema.getToolsets());
    }
    Map<String, List<String>> refs = schema.getToolsetRefs();
    if (refs != null && !refs.isEmpty()) {
      Map<String, ToolDefinition> toolsByName = schema.getToolsByName();
      for (Map.Entry<String, List<String>> entry : refs.entrySet()) {
        ToolsetDefinition toolset = toolsets.computeIfAbsent(entry.getKey(), key -> new ToolsetDefinition());
        if (toolset.getName() == null || toolset.getName().isBlank()) {
          toolset.setName(entry.getKey());
        }
        List<ToolDefinition> tools = toolset.getTools();
        if (tools == null) {
          tools = new ArrayList<>();
          toolset.setTools(tools);
        }
        if (entry.getValue() != null) {
          for (String ref : entry.getValue()) {
            ToolDefinition tool = toolsByName == null ? null : toolsByName.get(ref);
            if (tool == null) {
              throw new IllegalStateException("Tool not found for toolset " + entry.getKey() + ": " + ref);
            }
            tools.add(tool);
          }
        }
      }
    }
    return toolsets;
  }

  private Map<String, Object> interpolateConfig(Map<String, Object> config, Map<String, String> env) {
    Map<String, Object> result = new LinkedHashMap<>();
    for (Map.Entry<String, Object> entry : config.entrySet()) {
      result.put(entry.getKey(), interpolateValue(entry.getValue(), env));
    }
    return result;
  }

  private Object interpolateValue(Object value, Map<String, String> env) {
    if (value instanceof String) {
      return envInterpolator.interpolate((String) value, env);
    }
    if (value instanceof Map<?, ?>) {
      Map<String, Object> nested = new LinkedHashMap<>();
      for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
        Object key = entry.getKey();
        if (key != null) {
          nested.put(key.toString(), interpolateValue(entry.getValue(), env));
        }
      }
      return nested;
    }
    if (value instanceof List<?>) {
      List<Object> items = new ArrayList<>();
      for (Object item : (List<?>) value) {
        items.add(interpolateValue(item, env));
      }
      return items;
    }
    return value;
  }
}

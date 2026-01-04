package com.googleapis.toolbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.googleapis.toolbox.server.mcp.McpRequestHandler;
import com.googleapis.toolbox.server.stdio.StdioRunner;
import java.util.Arrays;

@SpringBootApplication
public class Application {
  private static final Logger logger = LoggerFactory.getLogger(Application.class);

  public static void main(String[] args) {
    if (isStdioMode(args)) {
      String[] filteredArgs = Arrays.stream(args)
          .filter(arg -> !arg.equals("--stdio"))
          .toArray(String[]::new);
      ConfigurableApplicationContext context = new SpringApplicationBuilder(Application.class)
          .web(WebApplicationType.NONE)
          .run(filteredArgs);
      ObjectMapper objectMapper = context.getBean(ObjectMapper.class);
      McpRequestHandler handler = context.getBean(McpRequestHandler.class);
      new StdioRunner(objectMapper, handler).run();
      context.close();
      return;
    }

    SpringApplication.run(Application.class, args);
    logger.info("Java Toolbox started");
  }

  private static boolean isStdioMode(String[] args) {
    for (String arg : args) {
      if ("--stdio".equals(arg)) {
        return true;
      }
    }
    return false;
  }
}

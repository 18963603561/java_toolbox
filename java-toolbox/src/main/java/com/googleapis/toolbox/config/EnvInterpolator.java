package com.googleapis.toolbox.config;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class EnvInterpolator {
  private static final Pattern VAR_PATTERN = Pattern.compile("\\$\\{([^}]+)}");

  public String interpolate(String input, Map<String, String> env) {
    if (input == null) {
      return null;
    }
    Matcher matcher = VAR_PATTERN.matcher(input);
    if (!matcher.find()) {
      return input;
    }

    StringBuffer result = new StringBuffer();
    do {
      String token = matcher.group(1);
      String name = token;
      String fallback = null;
      int idx = token.indexOf(':');
      if (idx >= 0) {
        name = token.substring(0, idx);
        fallback = token.substring(idx + 1);
      }
      String value = env != null ? env.get(name) : null;
      if (value == null) {
        if (fallback == null) {
          throw new IllegalArgumentException("Missing environment variable: " + name);
        }
        value = fallback;
      }
      matcher.appendReplacement(result, Matcher.quoteReplacement(value));
    } while (matcher.find());
    matcher.appendTail(result);
    return result.toString();
  }
}

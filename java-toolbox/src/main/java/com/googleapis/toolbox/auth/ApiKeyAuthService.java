package com.googleapis.toolbox.auth;

import org.springframework.stereotype.Component;

@Component
public class ApiKeyAuthService implements AuthService {
  private final ToolboxAuthConfig config;

  public ApiKeyAuthService(ToolboxAuthConfig config) {
    this.config = config;
  }

  @Override
  public AuthContext authenticate(String credential) {
    String apiKey = config.getApiKey();
    if (apiKey != null && !apiKey.isBlank() && apiKey.equals(credential)) {
      return new AuthContext("apiKey", false);
    }
    throw new AuthException("Invalid API key");
  }
}

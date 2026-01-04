package com.googleapis.toolbox.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AuthFilter extends OncePerRequestFilter {
  public static final String AUTH_CONTEXT_ATTRIBUTE = "AUTH_CONTEXT";

  private final ToolboxAuthConfig config;
  private final AuthService authService;

  public AuthFilter(ToolboxAuthConfig config, AuthService authService) {
    this.config = config;
    this.authService = authService;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    return !(path.equals("/mcp") || path.startsWith("/mcp/"));
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {
    if (!config.isEnabled()) {
      request.setAttribute(AUTH_CONTEXT_ATTRIBUTE, new AuthContext("anonymous", true));
      filterChain.doFilter(request, response);
      return;
    }

    String headerName = config.getHeaderName();
    if (headerName == null || headerName.isBlank()) {
      headerName = "X-API-Key";
    }
    String credential = request.getHeader(headerName);
    if (credential == null || credential.isBlank()) {
      if (config.isRequired()) {
        reject(response, "Missing API key");
        return;
      }
      request.setAttribute(AUTH_CONTEXT_ATTRIBUTE, new AuthContext("anonymous", true));
      filterChain.doFilter(request, response);
      return;
    }

    try {
      AuthContext context = authService.authenticate(credential);
      request.setAttribute(AUTH_CONTEXT_ATTRIBUTE, context);
      filterChain.doFilter(request, response);
    } catch (AuthException ex) {
      reject(response, ex.getMessage());
    }
  }

  private void reject(HttpServletResponse response, String message) throws IOException {
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType(MediaType.TEXT_PLAIN_VALUE);
    response.getWriter().write(message);
  }
}

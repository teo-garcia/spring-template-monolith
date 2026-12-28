package com.teogarcia.springmonolith.shared.filter;

import java.io.IOException;
import java.net.URI;

import org.springframework.web.filter.OncePerRequestFilter;

import com.teogarcia.springmonolith.config.AppProperties;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Mirrors Helmet defaults from the Nest template. */
public class SecurityHeadersFilter extends OncePerRequestFilter {

  private static final String BASE_POLICY = "default-src 'self'; frame-ancestors 'none'";
  private final boolean docsEnabled;
  private final String docsPolicy;

  public SecurityHeadersFilter(AppProperties props) {
    docsEnabled = props.docsEnabled();
    String policy = BASE_POLICY + "; style-src 'self' 'unsafe-inline'; img-src 'self' data:";
    if (docsEnabled) {
      URI server = URI.create(props.openapiServerUrl());
      String scheme = server.getScheme();
      if (server.getHost() != null
          && ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
        policy += "; connect-src 'self' " + scheme + "://" + server.getHost();
        if (server.getPort() != -1) {
          policy += ":" + server.getPort();
        }
      }
    }
    docsPolicy = policy;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    response.setHeader("X-Content-Type-Options", "nosniff");
    response.setHeader("X-Frame-Options", "DENY");
    response.setHeader("X-XSS-Protection", "0");
    response.setHeader("Referrer-Policy", "no-referrer");
    response.setHeader("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
    boolean swaggerPage =
        docsEnabled
            && request.getRequestURI().equals(request.getContextPath() + "/swagger-ui/index.html");
    response.setHeader("Content-Security-Policy", swaggerPage ? docsPolicy : BASE_POLICY);
    if (request.isSecure()) {
      response.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
    }
    chain.doFilter(request, response);
  }
}

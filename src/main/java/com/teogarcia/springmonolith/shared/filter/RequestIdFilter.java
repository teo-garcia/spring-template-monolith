package com.teogarcia.springmonolith.shared.filter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.slf4j.event.Level;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Propagates X-Request-ID through the request lifecycle. If the header is absent or not 1-128
 * characters of letters, digits, dot, underscore or hyphen, a UUID is generated. The id is exposed
 * as request attribute "requestId", response header, and MDC key "request_id".
 */
public class RequestIdFilter extends OncePerRequestFilter {

  public static final String HEADER = "X-Request-ID";
  public static final String MDC_KEY = "request_id";
  private static final Logger log = LoggerFactory.getLogger(RequestIdFilter.class);
  public static final String ATTR = "requestId";

  private static final Pattern VALID = Pattern.compile("[A-Za-z0-9._-]{1,128}");

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    String requestId = request.getHeader(HEADER);
    if (requestId == null || !VALID.matcher(requestId).matches()) {
      requestId = UUID.randomUUID().toString();
    }
    String previous = MDC.get(MDC_KEY);
    long start = System.nanoTime();
    MDC.put(MDC_KEY, requestId);
    boolean completed = false;
    try {
      request.setAttribute(ATTR, requestId);
      request.setAttribute("_start", start);
      response.setHeader(HEADER, requestId);
      chain.doFilter(request, response);
      completed = true;
    } finally {
      try {
        // Include short-circuit responses from filters before the MVC handler.
        int status = completed || response.isCommitted() ? response.getStatus() : 500;
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        var level = status >= 500 ? Level.ERROR : status >= 400 ? Level.WARN : Level.INFO;
        var event =
            log.atLevel(level)
                .addKeyValue("request_id", requestId)
                .addKeyValue("method", request.getMethod())
                .addKeyValue("route", pattern == null ? "unmatched" : pattern.toString())
                .addKeyValue("status", status)
                .addKeyValue("duration_ms", (System.nanoTime() - start) / 1_000_000.0);
        if (status >= 500)
          event.addKeyValue(
              "error_kind",
              request.getAttribute("databaseFailure") != null ? "database" : "application");
        SpanContext span = Span.current().getSpanContext();
        if (span.isValid())
          event.addKeyValue("trace_id", span.getTraceId()).addKeyValue("span_id", span.getSpanId());
        event.log("request");
      } finally {
        if (previous == null) MDC.remove(MDC_KEY);
        else MDC.put(MDC_KEY, previous);
      }
    }
  }
}

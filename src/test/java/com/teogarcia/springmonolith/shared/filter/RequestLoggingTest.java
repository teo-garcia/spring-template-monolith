package com.teogarcia.springmonolith.shared.filter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.HandlerMapping;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

class RequestLoggingTest {
  @Test
  void recordsFinalStatusOnceWithoutPrivateValues() throws Exception {
    var logger = (Logger) LoggerFactory.getLogger(RequestIdFilter.class);
    var events = new ListAppender<ILoggingEvent>();
    events.start();
    logger.addAppender(events);
    try {
      for (int status : new int[] {422, 429, 500}) {
        var req = new MockHttpServletRequest("GET", "/tasks/private-task");
        req.setQueryString("q=private-query");
        req.addHeader(RequestIdFilter.HEADER, "bad id");
        var res = new MockHttpServletResponse();
        var filter = new RequestIdFilter();
        if (status == 500) {
          assertThatThrownBy(
                  () ->
                      filter.doFilter(
                          req,
                          res,
                          (r, s) -> {
                            throw new IllegalStateException("private-error");
                          }))
              .isInstanceOf(IllegalStateException.class);
        } else {
          filter.doFilter(
              req,
              res,
              (r, s) -> {
                if (status == 422)
                  req.setAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE, "/tasks/{id}");
                res.setStatus(status);
              });
        }
        assertThat(MDC.get(RequestIdFilter.MDC_KEY)).isNull();
        assertThat(events.list).hasSize(1);
        var event = events.list.removeFirst();
        assertThat(event.getMessage()).isEqualTo("request");
        assertThat(event.getLevel().toString()).isEqualTo(status == 500 ? "ERROR" : "WARN");
        var fields = event.getKeyValuePairs();
        assertThat(fields.toString()).doesNotContain("private-", "bad id");
        assertThat(fields)
            .anyMatch(f -> f.key.equals("status") && f.value.equals(status))
            .anyMatch(f -> f.key.equals("duration_ms") && f.value instanceof Number)
            .anyMatch(
                f ->
                    f.key.equals("route")
                        && f.value.equals(status == 422 ? "/tasks/{id}" : "unmatched"))
            .anyMatch(
                f ->
                    f.key.equals("request_id")
                        && f.value.equals(res.getHeader(RequestIdFilter.HEADER)));
      }
    } finally {
      logger.detachAppender(events);
      events.stop();
    }
  }
}

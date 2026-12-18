package com.teogarcia.springmonolith.shared.filter;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.teogarcia.springmonolith.config.AppProperties;

import tools.jackson.databind.json.JsonMapper;

class RateLimitFilterTest {

  private final AppProperties props =
      new AppProperties(
          "test",
          "/api/v1",
          "1",
          Duration.ofSeconds(1),
          false,
          "/",
          false,
          "-",
          60,
          5,
          0,
          false,
          "info",
          "test");

  @Test
  void forgetsClientsOnceTheirWindowExpires() throws Exception {
    RateLimitFilter filter = new RateLimitFilter(props, JsonMapper.builder().build());
    for (int client = 1; client <= 3; client++) {
      MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/tasks");
      request.setRemoteAddr("192.0.2." + client);
      filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());
    }
    assertThat(filter.trackedClients()).isEqualTo(3);

    filter.removeExpiredWindows(Instant.now().getEpochSecond() + 120);

    assertThat(filter.trackedClients()).isZero();
  }
}

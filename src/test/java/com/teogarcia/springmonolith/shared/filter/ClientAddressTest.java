package com.teogarcia.springmonolith.shared.filter;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class ClientAddressTest {

  private static MockHttpServletRequest request(String forwardedFor) {
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/tasks");
    request.setRemoteAddr("10.0.0.9");
    if (forwardedFor != null) {
      request.addHeader("X-Forwarded-For", forwardedFor);
    }
    return request;
  }

  @Test
  void ignoresForwardedForWithoutTrustedProxy() {
    assertThat(ClientAddress.resolve(request("198.51.100.7"), 0)).isEqualTo("10.0.0.9");
  }

  @Test
  void usesTheEntryTheTrustedProxyAppended() {
    assertThat(ClientAddress.resolve(request("192.0.2.1, 198.51.100.7"), 1))
        .isEqualTo("198.51.100.7");
    assertThat(ClientAddress.resolve(request("192.0.2.1, 198.51.100.7"), 2)).isEqualTo("192.0.2.1");
  }

  @Test
  void fallsBackToThePeerWhenEntriesAreMissingOrInvalid() {
    assertThat(ClientAddress.resolve(request(null), 1)).isEqualTo("10.0.0.9");
    assertThat(ClientAddress.resolve(request("198.51.100.7"), 2)).isEqualTo("10.0.0.9");
    assertThat(ClientAddress.resolve(request("not-an-ip"), 1)).isEqualTo("10.0.0.9");
  }
}

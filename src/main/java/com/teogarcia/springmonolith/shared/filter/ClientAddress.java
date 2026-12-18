package com.teogarcia.springmonolith.shared.filter;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Resolves the address a request is rate limited by. With no trusted proxy the socket peer is used
 * and X-Forwarded-For is ignored. With N trusted proxy hops the Nth entry from the right is used:
 * each trusted proxy appends the address it saw, so entries further left are client-supplied.
 */
final class ClientAddress {

  private ClientAddress() {}

  static String resolve(HttpServletRequest request, int trustedHops) {
    String peer = request.getRemoteAddr();
    if (trustedHops < 1) {
      return peer;
    }
    List<String> entries = new ArrayList<>();
    for (String header : Collections.list(request.getHeaders("X-Forwarded-For"))) {
      for (String entry : header.split(",")) {
        entries.add(entry.trim());
      }
    }
    if (entries.size() < trustedHops) {
      return peer;
    }
    String candidate = entries.get(entries.size() - trustedHops);
    return isIpLiteral(candidate) ? candidate : peer;
  }

  private static boolean isIpLiteral(String value) {
    try {
      InetAddress.ofLiteral(value);
      return true;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }
}

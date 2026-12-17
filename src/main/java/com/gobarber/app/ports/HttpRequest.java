package com.gobarber.app.ports;

import java.util.Map;

public record HttpRequest(Map<String, String> body, Map<String, String> headers, String userId) {
  public HttpRequest(Map<String, String> body) {
    this(body, Map.of(), null);
  }

  public HttpRequest(Map<String, String> body, Map<String, String> headers) {
    this(body, headers, null);
  }

  public HttpRequest withUserId(String authenticatedUserId) {
    return new HttpRequest(this.body, this.headers, authenticatedUserId);
  }
}

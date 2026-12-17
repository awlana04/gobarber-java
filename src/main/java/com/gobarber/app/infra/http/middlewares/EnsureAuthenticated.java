package com.gobarber.app.infra.http.middlewares;

import java.util.Map;
import java.util.Optional;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.app.ports.HttpResponse;

import com.gobarber.core.adapters.models.ITokenAdapter;

import com.gobarber.domain.shared.Either;

public class EnsureAuthenticated {
  private final ITokenAdapter tokenAdapter;

  public EnsureAuthenticated(ITokenAdapter tokenAdapter) {
    this.tokenAdapter = tokenAdapter;
  }

  public Either<HttpResponse, HttpRequest> handle(HttpRequest request) {
    String authHeader = request.headers().get("authorization");

    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      return Either.left(HttpResponse.status(401, Map.of("error", "JWT token is missing")));
    }

    String token = authHeader.substring(7).trim();
    Optional<String> userIdOrEmpty = this.tokenAdapter.verifyToken(token);

    if (userIdOrEmpty.isEmpty()) {
      return Either.left(HttpResponse.status(401, Map.of("error", "Invalid or expired JWT token")));
    }

    return Either.right(request.withUserId(userIdOrEmpty.get()));
  }
}

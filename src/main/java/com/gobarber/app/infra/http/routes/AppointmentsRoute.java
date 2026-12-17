package com.gobarber.app.infra.http.routes;

import com.gobarber.app.infra.http.middlewares.EnsureAuthenticated;
import com.gobarber.app.ports.HttpRequest;
import com.gobarber.app.ports.HttpResponse;
import com.gobarber.app.utils.JsonMapper;
import com.gobarber.core.bases.Controller;
import com.gobarber.core.factories.AppointmentsFactory;
import com.gobarber.domain.shared.Either;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class AppointmentsRoute {
  public static void register(HttpServer server, AppointmentsFactory.AppointmentsModule appointmentModule,
      EnsureAuthenticated authMiddleware) {

    server.createContext("/appointments",
        exchange -> handleAuthenticatedPost(exchange, authMiddleware, appointmentModule.createAppointmentController()));
  }

  private static void handleAuthenticatedPost(HttpExchange exchange, EnsureAuthenticated authMiddleware,
      Controller<?> controller) throws IOException {
    try {
      if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
        sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
        return;
      }

      String rawBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
      Map<String, String> parsedBody = JsonMapper.parseBody(rawBody);

      Map<String, String> headers = new HashMap<>();
      exchange.getRequestHeaders().forEach((key, values) -> {
        if (!values.isEmpty())
          headers.put(key.toLowerCase(), values.get(0));
      });

      var rawRequest = new HttpRequest(parsedBody, headers);
      var authResult = authMiddleware.handle(rawRequest);

      if (authResult instanceof Either.Left<HttpResponse, HttpRequest> unauthorized) {
        HttpResponse errorRes = unauthorized.value();
        sendJson(exchange, errorRes.statusCode(), JsonMapper.toJson(errorRes.body()));
        return;
      }

      HttpRequest authenticatedRequest = ((Either.Right<HttpResponse, HttpRequest>) authResult).value();
      HttpResponse response = controller.execute(authenticatedRequest);

      sendJson(exchange, response.statusCode(), JsonMapper.toJson(response.body()));

    } catch (Exception exception) {
      exception.printStackTrace();
      sendJson(exchange, 500, "{\"error\":\"Internal Server Error\"}");
    }
  }

  private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
    byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

    exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
    exchange.sendResponseHeaders(status, bytes.length);
    exchange.getResponseBody().write(bytes);
    exchange.close();
  }
}

package com.gobarber;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;

import com.gobarber.app.infra.database.JsonDatabaseServer;
import com.gobarber.app.infra.http.middlewares.EnsureAuthenticated;
import com.gobarber.app.infra.http.routes.AppointmentsRoute;
import com.gobarber.app.infra.http.routes.BarbersRoute;
import com.gobarber.app.infra.http.routes.UsersRoute;
import com.gobarber.core.adapters.implementations.TokenAdapter;
import com.gobarber.core.factories.AppointmentsFactory;
import com.gobarber.core.factories.BarberFactory;
import com.gobarber.core.factories.UserFactory;

public class Main {
  public static void main(String[] args) throws Exception {
    int port = 3333;
    HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

    var database = new JsonDatabaseServer("database/database.json", "database/base-database.json");

    var tokenAdapter = new TokenAdapter();
    var authMiddleware = new EnsureAuthenticated(tokenAdapter);

    var userModule = UserFactory.make(database.users());
    var barberModule = BarberFactory.make(database.barbers(), database.users());
    var appointmentModule = AppointmentsFactory.make(database.appointments(), database.barbers(), database.users());

    UsersRoute.register(server, userModule);
    BarbersRoute.register(server, barberModule, authMiddleware);
    AppointmentsRoute.register(server, appointmentModule, authMiddleware);

    server.setExecutor(null);
    server.start();

    System.out.println("Server running on http://localhost:" + port);
  }
}

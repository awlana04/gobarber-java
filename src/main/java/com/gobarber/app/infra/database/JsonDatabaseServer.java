package com.gobarber.app.infra.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.entities.User;

import com.gobarber.domain.interfaces.IAppointmentRepository;
import com.gobarber.domain.interfaces.IBarberRepository;
import com.gobarber.domain.interfaces.IUserRepository;

public class JsonDatabaseServer {
  private final Path filePath;
  private final Path baseFilePath;

  private final User.Factory userFactory = new User.Factory();
  private final Barber.Factory barberFactory = new Barber.Factory();
  private final Appointments.Factory appointmentFactory = new Appointments.Factory();

  private final IUserRepository userRepo;
  private final IBarberRepository barberRepo;
  private final IAppointmentRepository appointmentRepo;

  public JsonDatabaseServer(String path, String basePath) {
    this.filePath = Path.of(path);
    this.baseFilePath = (basePath != null && !basePath.isBlank()) ? Path.of(basePath) : null;
    initFile();

    this.userRepo = new UserRepoAdapter();
    this.barberRepo = new BarberRepoAdapter();
    this.appointmentRepo = new AppointmentRepoAdapter();
  }

  public JsonDatabaseServer(String path) {
    this(path, null);
  }

  public IUserRepository users() {
    return this.userRepo;
  }

  public IBarberRepository barbers() {
    return this.barberRepo;
  }

  public IAppointmentRepository appointments() {
    return this.appointmentRepo;
  }

  private void initFile() {
    try {
      if (filePath.getParent() != null) {
        Files.createDirectories(filePath.getParent());
      }
      if (!Files.exists(filePath)) {
        if (baseFilePath != null && Files.exists(baseFilePath)) {
          Files.copy(baseFilePath, filePath, StandardCopyOption.REPLACE_EXISTING);
        } else {
          Files.writeString(filePath, "{\n  \"users\": [],\n  \"barbers\": [],\n  \"appointments\": []\n}");
        }
      }
    } catch (Exception e) {
      throw new RuntimeException("Erro ao inicializar database.json", e);
    }
  }

  private String extractArraySection(String sectionName) {
    try {
      initFile();
      String content = Files.readString(filePath);
      Matcher m = Pattern.compile("\"" + sectionName + "\"\\s*:\\s*\\[(.*?)\\]", Pattern.DOTALL).matcher(content);
      return m.find() ? m.group(1) : "";
    } catch (Exception e) {
      throw new RuntimeException("Erro ao ler seção " + sectionName, e);
    }
  }

  private List<User> readUsers() {
    List<User> list = new LinkedList<>();
    Matcher m = Pattern.compile("\\{([^}]+)\\}").matcher(extractArraySection("users"));
    while (m.find()) {
      String obj = m.group(1);
      String id = extractField(obj, "id");
      String name = extractField(obj, "name");
      String email = extractField(obj, "email");
      String password = extractField(obj, "password");
      String location = extractField(obj, "location");
      Instant createdAt = parseInstant(extractField(obj, "createdAt"));
      Instant updatedAt = parseInstant(extractField(obj, "updatedAt"));

      list.add(
          userFactory.reconstitute(new User.CreateProps(name, email, password, location), id, createdAt, updatedAt));
    }
    return list;
  }

  private List<Barber> readBarbers() {
    List<Barber> list = new LinkedList<>();
    Matcher m = Pattern.compile("\\{([^}]+)\\}").matcher(extractArraySection("barbers"));
    while (m.find()) {
      String obj = m.group(1);
      String id = extractField(obj, "id");
      String name = extractField(obj, "name");
      String location = extractField(obj, "location");
      String description = extractField(obj, "description");
      boolean openAtNight = Boolean.parseBoolean(extractField(obj, "openAtNight"));
      boolean openOnWeekends = Boolean.parseBoolean(extractField(obj, "openOnWeekends"));
      String userId = extractField(obj, "userId");
      Instant createdAt = parseInstant(extractField(obj, "createdAt"));
      Instant updatedAt = parseInstant(extractField(obj, "updatedAt"));

      list.add(barberFactory.reconstitute(
          new Barber.CreateProps(name, location, description, openAtNight, openOnWeekends, userId), id, createdAt,
          updatedAt));
    }
    return list;
  }

  private List<Appointments> readAppointments() {
    List<Appointments> list = new LinkedList<>();
    Matcher m = Pattern.compile("\\{([^}]+)\\}").matcher(extractArraySection("appointments"));
    while (m.find()) {
      String obj = m.group(1);
      String id = extractField(obj, "id");
      String barberId = extractField(obj, "barberId");
      String userId = extractField(obj, "userId");
      Instant solicitedDate = parseInstant(extractField(obj, "solicitedDate"));
      Instant createdAt = parseInstant(extractField(obj, "createdAt"));
      Instant updatedAt = parseInstant(extractField(obj, "updatedAt"));

      list.add(appointmentFactory.reconstitute(
          new Appointments.CreateProps(barberId, userId, solicitedDate, createdAt, updatedAt), id, createdAt,
          updatedAt));
    }
    return list;
  }

  private void writeDatabase(List<User> users, List<Barber> barbers, List<Appointments> appointments) {
    try {
      StringBuilder sb = new StringBuilder("{\n");

      sb.append("  \"users\": [\n");
      for (int i = 0; i < users.size(); i++) {
        User u = users.get(i);
        sb.append(String.format(
            "    {\"id\":\"%s\",\"name\":\"%s\",\"email\":\"%s\",\"password\":\"%s\",\"location\":\"%s\",\"createdAt\":\"%s\",\"updatedAt\":\"%s\"}%s\n",
            u.getId(), u.name.value, u.email.value, u.password, u.location.value, u.getCreatedAt(), u.getUpdatedAt(),
            i < users.size() - 1 ? "," : ""));
      }
      sb.append("  ],\n");

      sb.append("  \"barbers\": [\n");
      for (int i = 0; i < barbers.size(); i++) {
        Barber b = barbers.get(i);
        sb.append(String.format(
            "    {\"id\":\"%s\",\"name\":\"%s\",\"location\":\"%s\",\"description\":\"%s\",\"openAtNight\":%s,\"openOnWeekends\":%s,\"userId\":\"%s\",\"createdAt\":\"%s\",\"updatedAt\":\"%s\"}%s\n",
            b.getId(), b.name.value, b.location.value, b.description.value, b.openAtNight, b.openOnWeekends, b.userId,
            b.getCreatedAt(), b.getUpdatedAt(), i < barbers.size() - 1 ? "," : ""));
      }
      sb.append("  ],\n");

      sb.append("  \"appointments\": [\n");
      for (int i = 0; i < appointments.size(); i++) {
        Appointments a = appointments.get(i);
        sb.append(String.format(
            "    {\"id\":\"%s\",\"barberId\":\"%s\",\"userId\":\"%s\",\"solicitedDate\":\"%s\",\"createdAt\":\"%s\",\"updatedAt\":\"%s\"}%s\n",
            a.getId(), a.barberId, a.userId, a.solicitedDate, a.getCreatedAt(), a.getUpdatedAt(),
            i < appointments.size() - 1 ? "," : ""));
      }
      sb.append("  ]\n}");

      Files.writeString(filePath, sb.toString());
    } catch (Exception e) {
      throw new RuntimeException("Erro ao salvar database.json", e);
    }
  }

  private class UserRepoAdapter implements IUserRepository {
    @Override
    public Optional<User> findById(String id) {
      return readUsers().stream().filter(u -> u.getId().equals(id)).findFirst();
    }

    @Override
    public Optional<User> findByEmail(String email) {
      return readUsers().stream().filter(u -> u.email.value.equals(email)).findFirst();
    }

    @Override
    public User save(User user) {
      var users = readUsers();
      users.add(user);
      writeDatabase(users, readBarbers(), readAppointments());
      return user;
    }
  }

  private class BarberRepoAdapter implements IBarberRepository {
    @Override
    public Optional<Barber> findById(String id) {
      return readBarbers().stream().filter(b -> b.getId().equals(id)).findFirst();
    }

    @Override
    public Optional<Barber> findByUserId(String userId) {
      return readBarbers().stream().filter(b -> b.userId.equals(userId)).findFirst();
    }

    @Override
    public Barber save(Barber barber) {
      var barbers = readBarbers();
      barbers.add(barber);
      writeDatabase(readUsers(), barbers, readAppointments());
      return barber;
    }
  }

  private class AppointmentRepoAdapter implements IAppointmentRepository {
    @Override
    public Optional<Appointments> findById(String id) {
      return readAppointments().stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    @Override
    public Optional<Appointments> findByBarberIdAndDate(String barberId, Instant solicitedDate) {
      return readAppointments().stream()
          .filter(a -> a.barberId.equals(barberId) && a.solicitedDate.equals(solicitedDate)).findFirst();
    }

    @Override
    public List<Appointments> findAllBySolicitedDateBetween(Instant start, Instant end) {
      return readAppointments().stream().filter(a -> !a.solicitedDate.isBefore(start) && !a.solicitedDate.isAfter(end))
          .toList();
    }

    @Override
    public List<Appointments> findAllByUserId(String userId) {
      return readAppointments().stream().filter(a -> a.userId.equals(userId)).toList();
    }

    @Override
    public Appointments save(Appointments appointment) {
      var appointments = readAppointments();
      appointments.add(appointment);
      writeDatabase(readUsers(), readBarbers(), appointments);
      return appointment;
    }
  }

  private String extractField(String json, String key) {
    Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(?:\"([^\"]*)\"|([^,\\}\\s]+))").matcher(json);
    if (!m.find())
      return null;
    return m.group(1) != null ? m.group(1) : m.group(2);
  }

  private Instant parseInstant(String value) {
    return (value != null && !value.equals("null")) ? Instant.parse(value) : Instant.now();
  }
}

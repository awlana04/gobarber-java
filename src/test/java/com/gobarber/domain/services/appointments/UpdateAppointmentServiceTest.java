
package com.gobarber.domain.services.appointments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.AppointmentRepositoryError;
import com.gobarber.domain.shared.errors.InvalidAppointmentError;
import com.gobarber.domain.shared.errors.InvalidSolicitedDateError;
import com.gobarber.domain.usecases.AppointmentsUsecase;
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.shared.BaseTest;

class UpdateAppointmentServiceTest extends BaseTest<UpdateAppointmentService> {

  private record SutOutput(UpdateAppointmentService sut, InMemoryAppointmentRepository appointmentsRepository) {}

  private final Appointments.Factory appointmentFactory = new Appointments.Factory();

  private SutOutput env;

  private SutOutput makeSut() {
    var appointmentsRepository = new InMemoryAppointmentRepository();
    var appointmentsUsecase = new AppointmentsUsecase(appointmentsRepository);

    this.sut = new UpdateAppointmentService(appointmentsRepository, appointmentsUsecase);

    return new SutOutput(this.sut, appointmentsRepository);
  }

  @BeforeEach
  void setUp() {
    env = makeSut();
  }

  private Appointments createAppointment(String barberId, String userId, Instant solicitedDate) {
    Instant createdAt = Instant.now().minus(2, ChronoUnit.DAYS);

    var appointmentOrError = appointmentFactory
        .create(new Appointments.CreateProps(barberId, userId, solicitedDate, createdAt, createdAt));

    var appointment = ((Either.Right<AppError, Appointments>) appointmentOrError).value();

    return env.appointmentsRepository().save(appointment);
  }

  @Test
  void shouldBeAbleToUpdateAnAppointment() {
    Instant originalDate = Instant.now().plus(1, ChronoUnit.DAYS);
    Instant newDate = Instant.now().plus(3, ChronoUnit.DAYS);

    var appointment = createAppointment("barber-1", "user-1", originalDate);

    var response = env.sut().handle(new UpdateAppointmentService.Request(appointment.getId(), newDate));

    assertTrue(response.isRight());

    var data = ((Either.Right<AppError, UpdateAppointmentService.Response>) response).value();

    assertEquals(appointment.getId(), data.output().id());
    assertEquals(newDate, data.output().solicitedDate());
    assertEquals(appointment.getCreatedAt(), data.output().createdAt());
    assertNotNull(data.output().updatedAt());
    assertEquals(1, env.appointmentsRepository().items.size());
    assertEquals(newDate, env.appointmentsRepository().items.get(0).solicitedDate);
  }

  @Test
  void shouldNotUpdateAppointmentWhenIdIsMissing() {
    var response = env.sut().handle(new UpdateAppointmentService.Request("", Instant.now().plus(1, ChronoUnit.DAYS)));

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<AppError, UpdateAppointmentService.Response> left) {
      assertInstanceOf(InvalidAppointmentError.class, left.value());
      assertEquals(InvalidAppointmentError.Reason.MISSING_ID, left.value().reason);
    }

    assertTrue(env.appointmentsRepository().items.isEmpty());
  }

  @Test
  void shouldNotUpdateAppointmentWhenItDoesNotExist() {
    var error = assertThrows(AppointmentRepositoryError.class, () -> {
      env.sut()
          .handle(new UpdateAppointmentService.Request("invalid-appointment", Instant.now().plus(1, ChronoUnit.DAYS)));
    });

    assertEquals(AppointmentRepositoryError.Reason.NOT_FOUND, error.reason);
    assertTrue(env.appointmentsRepository().items.isEmpty());
  }

  @Test
  void shouldReturnLeftWhenSolicitedDateIsNull() {
    Instant originalDate = Instant.now().plus(1, ChronoUnit.DAYS);
    var appointment = createAppointment("barber-1", "user-1", originalDate);

    var response = env.sut().handle(new UpdateAppointmentService.Request(appointment.getId(), null));

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<AppError, UpdateAppointmentService.Response> left) {
      assertInstanceOf(InvalidSolicitedDateError.class, left.value());
    }

    assertEquals(1, env.appointmentsRepository().items.size());
    assertEquals(originalDate, env.appointmentsRepository().items.get(0).solicitedDate);
  }

  @Test
  void shouldNotUpdateAppointmentWhenBarberIsAlreadyBookedAtDate() {
    Instant firstDate = Instant.now().plus(1, ChronoUnit.DAYS);
    Instant secondDate = Instant.now().plus(2, ChronoUnit.DAYS);

    var firstAppointment = createAppointment("barber-1", "user-1", firstDate);
    createAppointment("barber-1", "user-2", secondDate);

    var error = assertThrows(AppointmentRepositoryError.class, () -> {
      env.sut().handle(new UpdateAppointmentService.Request(firstAppointment.getId(), secondDate));
    });

    assertEquals(AppointmentRepositoryError.Reason.ALREADY_BOOKED, error.reason);
    assertEquals(2, env.appointmentsRepository().items.size());
    assertEquals(firstDate, env.appointmentsRepository().items.get(0).solicitedDate);
  }
}

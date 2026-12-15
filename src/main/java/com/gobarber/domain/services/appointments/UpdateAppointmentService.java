
package com.gobarber.domain.services.appointments;

import java.time.Instant;

import com.gobarber.domain.bases.Service;
import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.interfaces.IAppointmentRepository;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.AppointmentRepositoryError;
import com.gobarber.domain.shared.errors.InvalidAppointmentError;
import com.gobarber.domain.shared.errors.InvalidSolicitedDateError;
import com.gobarber.domain.usecases.AppointmentsUsecase;

/**
 * Updates an existing appointment.
 */
public class UpdateAppointmentService
    extends
      Service<UpdateAppointmentService.Request, UpdateAppointmentService.Response, IAppointmentRepository, AppointmentsUsecase, Appointments.Factory> {

  public record Request(String id, Instant solicitedDate) implements ServiceRequest {}

  public record AppointmentOutput(String id, String barberId, String userId, Instant solicitedDate, Instant createdAt,
      Instant updatedAt) implements ServiceOutput {}

  public record Response(AppointmentOutput output) implements ServiceResponse<AppointmentOutput> {}

  public UpdateAppointmentService(IAppointmentRepository appointmentsRepository,
      AppointmentsUsecase appointmentsUsecase) {

    super(appointmentsRepository, appointmentsUsecase, new Appointments.Factory());
  }

  @Override
  public Either<AppError, Response> handle(Request request) {

    // Validate appointment ID
    if (request.id() == null || request.id().isBlank()) {
      return Either.left(InvalidAppointmentError.missingId());
    }

    // Find existing appointment
    Appointments currentAppointment = this.usecase.checkAppointmentDoesNotExists(request.id());

    // Validate requested date
    if (request.solicitedDate() == null) {
      return Either.left(InvalidSolicitedDateError.beforeCreationDate());
    }

    // Check barber availability
    this.repository.findByBarberIdAndDate(currentAppointment.barberId, request.solicitedDate())
        .filter(appointment -> !appointment.getId().equals(currentAppointment.getId())).ifPresent(appointment -> {
          throw AppointmentRepositoryError.barberAlreadyBooked(currentAppointment.barberId,
              request.solicitedDate().toString());
        });

    // Update appointment
    var appointmentOrError = this.entityFactory.update(currentAppointment,
        new Appointments.UpdateProps(request.solicitedDate()));

    if (appointmentOrError instanceof Either.Left<AppError, Appointments> left) {
      return Either.left(left.value());
    }

    Appointments updatedAppointment = ((Either.Right<AppError, Appointments>) appointmentOrError).value();

    // Save updated appointment
    Appointments savedAppointment = this.repository.save(updatedAppointment);

    AppointmentOutput output = new AppointmentOutput(savedAppointment.getId(), savedAppointment.barberId,
        savedAppointment.userId, savedAppointment.solicitedDate, savedAppointment.getCreatedAt(),
        savedAppointment.getUpdatedAt());

    return Either.right(new Response(output));
  }
}

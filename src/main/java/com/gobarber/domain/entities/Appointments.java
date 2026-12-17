package com.gobarber.domain.entities;

import java.time.Instant;

import com.gobarber.domain.bases.Entity;
import com.gobarber.domain.interfaces.EntityFactory;

import com.gobarber.domain.entities.interfaces.AppointmentsProps;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

import com.gobarber.domain.shared.errors.InvalidAppointmentError;
import com.gobarber.domain.shared.errors.InvalidSolicitedDateError;

public class Appointments extends Entity<AppointmentsProps> {
  public record CreateProps(String barberId, String userId, Instant solicitedDate, Instant createdAt,
      Instant updatedAt) {}

  public record UpdateProps(Instant solicitedDate) {
    public boolean isEmpty() {
      return solicitedDate == null;
    }

    public static Builder builder() {
      return new Builder();
    }
    public static class Builder {
      private Instant solicitedDate;

      public Builder solicitedDate(Instant solicitedDate) {
        this.solicitedDate = solicitedDate;
        return this;
      }

      public UpdateProps build() {
        return new UpdateProps(solicitedDate);
      }
    }
  }

  public String barberId;
  public String userId;
  public Instant solicitedDate;

  private Appointments(String id, AppointmentsProps props, Instant createdAt, Instant updatedAt) {
    super(id, props, createdAt, updatedAt);

    this.barberId = props.barberId();
    this.userId = props.userId();
    this.solicitedDate = props.solicitedDate();
  }

  private Appointments(AppointmentsProps props, String id, Instant createdAt, Instant updatedAt) {
    super(id, props, createdAt, updatedAt);
    this.barberId = props.barberId();
    this.userId = props.userId();
    this.solicitedDate = props.solicitedDate();
  }

  public static class Factory implements EntityFactory<Appointments, CreateProps, UpdateProps> {
    @Override
    public Either<AppError, Appointments> create(CreateProps props) {
      if (props.solicitedDate().isBefore(props.createdAt())) {
        return Either.left(InvalidSolicitedDateError.beforeCreationDate());
      }

      var validatedProps = new AppointmentsProps(props.barberId(), props.userId(), props.solicitedDate());

      return Either.right(new Appointments(null, validatedProps, props.createdAt(), props.updatedAt()));
    }

    @Override
    public Either<AppError, Appointments> update(Appointments currentAppointment, UpdateProps props) {
      if (currentAppointment == null || currentAppointment.getId() == null || currentAppointment.getId().isBlank()) {
        return Either.left(InvalidAppointmentError.missingId());
      }

      if (props == null || props.isEmpty()) {
        return Either.left(InvalidAppointmentError.emptyProps());
      }

      if (props.solicitedDate().isBefore(currentAppointment.getCreatedAt())) {
        return Either.left(InvalidSolicitedDateError.beforeCreationDate());
      }

      var validatedProps = new AppointmentsProps(currentAppointment.barberId, currentAppointment.userId,
          props.solicitedDate());

      return Either
          .right(new Appointments(currentAppointment.getId(), validatedProps, currentAppointment.getCreatedAt(), null));
    }

    public Appointments reconstitute(CreateProps props, String id, Instant createdAt, Instant updatedAt) {
      var appointmentProps = new AppointmentsProps(props.barberId(), props.userId(), props.solicitedDate());
      return new Appointments(appointmentProps, id, createdAt, updatedAt);
    }
  }
}

package com.gobarber.inmemory;

import java.time.Instant;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.interfaces.IAppointmentRepository;

/**
 * In-memory implementation of IAppointmentRepository for unit testing.
 */
public class InMemoryAppointmentRepository implements IAppointmentRepository {
  public final List<Appointments> items = new LinkedList<>();

  @Override
  public Optional<Appointments> findById(String id) {
    return items.stream().filter(appointment -> Objects.equals(appointment.getId(), id)).findFirst();
  }

  @Override
  public Optional<Appointments> findByBarberIdAndDate(String barberId, Instant solicitedDate) {
    return items.stream().filter(appointment -> Objects.equals(appointment.barberId, barberId)
        && Objects.equals(appointment.solicitedDate, solicitedDate)).findFirst();
  }

  @Override
  public Appointments save(Appointments appointment) {
    Optional<Appointments> existingAppointment = findById(appointment.getId());

    if (existingAppointment.isPresent()) {
      int index = items.indexOf(existingAppointment.get());
      items.set(index, appointment);
    } else {
      items.add(appointment);
    }

    return appointment;
  }
}

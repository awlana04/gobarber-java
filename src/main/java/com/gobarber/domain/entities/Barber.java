
package com.gobarber.domain.entities;

import java.time.Instant;

import com.gobarber.domain.bases.Entity;
import com.gobarber.domain.interfaces.EntityFactory;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

import com.gobarber.domain.shared.errors.InvalidBarberError;
import com.gobarber.domain.shared.errors.InvalidNameError;
import com.gobarber.domain.shared.errors.InvalidLocationError;
import com.gobarber.domain.entities.modules.Name;
import com.gobarber.domain.entities.modules.Location;

public class Barber extends Entity<Barber.BarberProps> {
  public record BarberProps(Name name, Location location, String description, boolean openAtNight,
      boolean openOnWeekends, String userId) {}

  public record CreateProps(String name, String location, String description, boolean openAtNight,
      boolean openOnWeekends, String userId) {}

  public record UpdateProps(String name, String location, String description, Boolean openAtNight,
      Boolean openOnWeekends) {
    public boolean isEmpty() {
      return (name == null || name.isBlank()) && (location == null || location.isBlank())
          && (description == null || description.isBlank()) && (openAtNight == null) && (openOnWeekends == null);
    }

    public static Builder builder() {
      return new Builder();
    }

    public static class Builder {
      private String name;
      private String location;
      private String description;
      private Boolean openAtNight;
      private Boolean openOnWeekends;

      public Builder name(String name) {
        this.name = name;
        return this;
      }

      public Builder description(String description) {
        this.description = description;
        return this;
      }

      public Builder location(String location) {
        this.location = location;
        return this;
      }

      public Builder openAtNight(Boolean openAtNight) {
        this.openAtNight = openAtNight;
        return this;
      }

      public Builder openOnWeekends(Boolean openOnWeekends) {
        this.openOnWeekends = openOnWeekends;
        return this;
      }

      public UpdateProps build() {
        return new UpdateProps(name, location, description, openAtNight, openOnWeekends);
      }
    }
  }

  private static final Name.Factory nameFactory = new Name.Factory();
  private static final Location.Factory locationFactory = new Location.Factory();

  public Name name;
  public Location location;
  public String description;
  public Boolean openAtNight;
  public Boolean openOnWeekends;
  public String userId;

  private Barber(String id, BarberProps props) {
    super(id, props);

    this.name = props.name();
    this.location = props.location();
    this.description = props.description();
    this.openAtNight = props.openAtNight();
    this.openOnWeekends = props.openOnWeekends();
    this.userId = props.userId();
  }

  private Barber(BarberProps props, String id, Instant createdAt, Instant updatedAt) {
    super(id, props, createdAt, updatedAt);
    this.name = props.name();
    this.location = props.location();
    this.description = props.description();
    this.openAtNight = props.openAtNight();
    this.openOnWeekends = props.openOnWeekends();
    this.userId = props.userId();
  }

  public static class Factory implements EntityFactory<Barber, CreateProps, UpdateProps> {
    @Override
    public Either<AppError, Barber> create(CreateProps props) {
      var nameOrError = nameFactory.create(props.name());

      if (nameOrError instanceof Either.Left<InvalidNameError, Name> left) {
        return Either.left(left.value());
      }

      Name validName = ((Either.Right<InvalidNameError, Name>) nameOrError).value();

      var locationOrError = locationFactory.create(props.location());

      if (locationOrError instanceof Either.Left<InvalidLocationError, Location> left) {
        return Either.left(left.value());
      }

      Location validLocation = ((Either.Right<InvalidLocationError, Location>) locationOrError).value();

      var validatedProps = new BarberProps(validName, validLocation, props.description(), props.openAtNight(),
          props.openOnWeekends(), props.userId());

      return Either.right(new Barber(null, validatedProps));
    }

    @Override
    public Either<AppError, Barber> update(Barber currentBarber, UpdateProps props) {
      if (currentBarber == null || currentBarber.getId() == null || currentBarber.getId().isBlank()) {
        return Either.left(InvalidBarberError.missingId());
      }

      if (props == null || props.isEmpty()) {
        return Either.left(InvalidBarberError.emptyProps());
      }

      Name updatedName = currentBarber.name;

      if (props.name() != null) {
        var nameOrError = nameFactory.create(props.name());

        if (nameOrError instanceof Either.Left<InvalidNameError, Name> left) {
          return Either.left(left.value());
        }

        updatedName = ((Either.Right<InvalidNameError, Name>) nameOrError).value();
      }

      Location updatedLocation = currentBarber.location;

      if (props.location() != null) {
        var locationOrError = locationFactory.create(props.location());

        if (locationOrError instanceof Either.Left<InvalidLocationError, Location> left) {
          return Either.left(left.value());
        }

        updatedLocation = ((Either.Right<InvalidLocationError, Location>) locationOrError).value();
      }

      String updatedDescription = (props.description() != null) ? props.description() : currentBarber.description;
      Boolean updatedOpenAtNight = (props.openAtNight() != null) ? props.openAtNight() : currentBarber.openAtNight;
      Boolean updatedOpenOnWeekends = (props.openOnWeekends() != null)
          ? props.openOnWeekends()
          : currentBarber.openOnWeekends;

      var validatedProps = new BarberProps(updatedName, updatedLocation, updatedDescription, updatedOpenAtNight,
          updatedOpenOnWeekends, currentBarber.userId);

      return Either.right(new Barber(currentBarber.getId(), validatedProps));
    }

    public Barber reconstitute(CreateProps props, String id, Instant createdAt, Instant updatedAt) {
      Name validName = ((Either.Right<InvalidNameError, Name>) nameFactory.create(props.name())).value();
      Location validLocation = ((Either.Right<InvalidLocationError, Location>) locationFactory.create(props.location()))
          .value();

      var barberProps = new BarberProps(validName, validLocation, props.description(), props.openAtNight(),
          props.openOnWeekends(), props.userId());

      return new Barber(barberProps, id, createdAt, updatedAt);
    }
  }
}

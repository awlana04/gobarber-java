
package com.gobarber.domain.entities;

import java.time.Instant;

import com.gobarber.domain.bases.Entity;
import com.gobarber.domain.entities.modules.Email;
import com.gobarber.domain.entities.modules.Name;
import com.gobarber.domain.interfaces.EntityFactory;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidEmailError;
import com.gobarber.domain.shared.errors.InvalidNameError;
import com.gobarber.domain.shared.errors.InvalidUserError;

public class User extends Entity<User.UserProps> {

  public record UserProps(Name name, Email email, String password, String location, String avatar) {
    public UserProps(Name name, Email email, String password, String location) {
      this(name, email, password, location, null);
    }
  }

  public record CreateProps(String name, String email, String password, String location, String avatar) {
    public CreateProps(String name, String email, String password, String location) {
      this(name, email, password, location, null);
    }
  }

  public record UpdateProps(String name, String password, String location) {
    public boolean isEmpty() {
      return (name == null || name.isBlank()) && (password == null || password.isBlank())
          && (location == null || location.isBlank());
    }

    public static Builder builder() {
      return new Builder();
    }

    public static class Builder {
      private String name;
      private String password;
      private String location;

      public Builder name(String name) {
        this.name = name;
        return this;
      }

      public Builder password(String password) {
        this.password = password;
        return this;
      }

      public Builder location(String location) {
        this.location = location;
        return this;
      }

      public UpdateProps build() {
        return new UpdateProps(name, password, location);
      }
    }
  }

  private static final Name.Factory nameFactory = new Name.Factory();
  private static final Email.Factory emailFactory = new Email.Factory();

  public Name name;
  public Email email;
  public String password;
  public String location;
  public String avatar;

  private User(String id, UserProps props) {
    super(id, props);

    this.name = props.name();
    this.email = props.email();
    this.password = props.password();
    this.location = props.location();
    this.avatar = props.avatar();
  }

  private User(UserProps props, String id, Instant createdAt, Instant updatedAt) {
    super(id, props, createdAt, updatedAt);

    this.name = props.name();
    this.email = props.email();
    this.password = props.password();
    this.location = props.location();
  }

  public static class Factory implements EntityFactory<User, CreateProps, UpdateProps> {

    @Override
    public Either<AppError, User> create(CreateProps props) {
      var nameOrError = nameFactory.create(props.name());

      if (nameOrError instanceof Either.Left<InvalidNameError, Name> left) {
        return Either.left(left.value());
      }

      Name validName = ((Either.Right<InvalidNameError, Name>) nameOrError).value();

      var emailOrError = emailFactory.create(props.email());

      if (emailOrError instanceof Either.Left<InvalidEmailError, Email> left) {
        return Either.left(left.value());
      }

      Email validEmail = ((Either.Right<InvalidEmailError, Email>) emailOrError).value();

      var validatedProps = new UserProps(validName, validEmail, props.password(), props.location(), props.avatar());

      return Either.right(new User(null, validatedProps));
    }

    @Override
    public Either<AppError, User> update(User currentUser, UpdateProps props) {
      if (currentUser == null || currentUser.getId() == null || currentUser.getId().isBlank()) {
        return Either.left(InvalidUserError.missingId());
      }

      if (props == null || props.isEmpty()) {
        return Either.left(InvalidUserError.emptyProps());
      }

      Name updatedName = currentUser.name;

      if (props.name() != null) {
        var nameOrError = nameFactory.create(props.name());

        if (nameOrError instanceof Either.Left<InvalidNameError, Name> left) {
          return Either.left(left.value());
        }

        updatedName = ((Either.Right<InvalidNameError, Name>) nameOrError).value();
      }

      String updatedPassword = props.password() != null ? props.password() : currentUser.password;
      String updatedLocation = props.location() != null ? props.location() : currentUser.location;

      var validatedProps = new UserProps(updatedName, currentUser.email, updatedPassword, updatedLocation,
          currentUser.avatar);

      return Either.right(new User(currentUser.getId(), validatedProps));
    }

    public User reconstitute(CreateProps props, String id, Instant createdAt, Instant updatedAt) {
      Name validName = ((Either.Right<InvalidNameError, Name>) nameFactory.create(props.name())).value();

      Email validEmail = ((Either.Right<InvalidEmailError, Email>) emailFactory.create(props.email())).value();

      var userProps = new UserProps(validName, validEmail, props.password(), props.location(), props.avatar());

      return new User(userProps, id, createdAt, updatedAt);
    }
  }
}

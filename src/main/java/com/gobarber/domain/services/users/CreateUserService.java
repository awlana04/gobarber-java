
package com.gobarber.domain.services.users;

import java.time.Instant;

import com.gobarber.domain.bases.Service;
import com.gobarber.domain.entities.User;
import com.gobarber.domain.interfaces.IUserRepository;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.usecases.UsersUsecase;

import com.gobarber.core.adapters.models.IHashAdapter;
import com.gobarber.core.adapters.models.ITokenAdapter;

public class CreateUserService
    extends
      Service<CreateUserService.Request, CreateUserService.Response, IUserRepository, UsersUsecase, User.Factory> {

  public record Request(String name, String email, String password, String location,
      String avatar) implements ServiceRequest {
    public Request(String name, String email, String password, String location) {
      this(name, email, password, location, null);
    }
  }

  public record UserOutput(String id, String name, String email, String location, String avatar, Instant createdAt,
      Instant updatedAt) implements ServiceOutput {}

  public record Response(UserOutput output, String token) implements ServiceResponse<UserOutput> {}

  private final IHashAdapter hashAdapter;
  private final ITokenAdapter tokenAdapter;

  public CreateUserService(IUserRepository usersRepository, UsersUsecase usersUsecase, IHashAdapter hashAdapter,
      ITokenAdapter tokenAdapter) {
    super(usersRepository, usersUsecase, new User.Factory());

    this.hashAdapter = hashAdapter;
    this.tokenAdapter = tokenAdapter;
  }

  @Override
  public Either<AppError, Response> handle(Request request) {
    this.usecase.checkUserAlreadyExists(request.email());

    var userOrError = this.entityFactory.create(new User.CreateProps(request.name(), request.email(),
        request.password(), request.location(), request.avatar()));

    if (userOrError instanceof Either.Left<AppError, User> left) {
      return Either.left(left.value());
    }

    User validUser = ((Either.Right<AppError, User>) userOrError).value();

    validUser.password = this.hashAdapter.generateHash(request.password());

    User savedUser = this.repository.save(validUser);

    String token = this.tokenAdapter.createToken(savedUser.getId());

    var userOutput = new UserOutput(savedUser.getId(), savedUser.name.value, savedUser.email.value,
        savedUser.location.value, savedUser.avatar, savedUser.getCreatedAt(), savedUser.getUpdatedAt());
    return Either.right(new Response(userOutput, token));
  }
}

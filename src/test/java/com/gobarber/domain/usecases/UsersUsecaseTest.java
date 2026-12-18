package com.gobarber.domain.usecases;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.shared.BaseTest;

import com.gobarber.inmemory.InMemoryUserRepository;

import com.gobarber.domain.entities.User;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

import com.gobarber.domain.shared.errors.UserRepositoryError;

class UsersUsecaseTest extends BaseTest<UsersUsecase> {
  private final User.Factory userFactory = new User.Factory();
  private InMemoryUserRepository usersRepository;
  private User user;

  @BeforeEach
  void setUp() {
    usersRepository = new InMemoryUserRepository();
    this.sut = new UsersUsecase(usersRepository);

    var response = userFactory.create(new User.CreateProps(name, email, password, location));
    user = ((Either.Right<AppError, User>) response).value();

    usersRepository.items.add(user);
  }

  @Test
  void shouldThrowErrorWhenUserAlreadyExists() {
    var error = assertThrows(UserRepositoryError.class, () -> {
      this.sut.checkUserAlreadyExists(user.email.value);
    });

    assertEquals(UserRepositoryError.Reason.ALREADY_EXISTS, error.reason);
    assertEquals(406, error.status);
  }

  @Test
  void shouldNotThrowErrorWhenUserDoesNotExistByEmail() {
    assertDoesNotThrow(() -> {
      this.sut.checkUserAlreadyExists("jane@doe.com");
    });
  }

  @Test
  void shouldThrowNotFoundErrorWhenUserDoesNotExistById() {
    var error = assertThrows(UserRepositoryError.class, () -> {
      this.sut.checkUserDoesNotExists("idthatdoesntexist");
    });

    assertEquals(UserRepositoryError.Reason.NOT_FOUND, error.reason);
    assertEquals(404, error.status);
  }

  @Test
  void shouldReturnUserWhenUserExistsById() {
    User foundUser = assertDoesNotThrow(() -> this.sut.checkUserDoesNotExists(user.getId()));

    assertNotNull(foundUser);
    assertEquals(user.getId(), foundUser.getId());
    assertEquals(user.email.value, foundUser.email.value);
  }
}

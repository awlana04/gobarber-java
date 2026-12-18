
package com.gobarber.domain.entities;

import static org.junit.jupiter.api.Assertions.*;

import com.gobarber.shared.BaseTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

import com.gobarber.domain.shared.errors.InvalidNameError;
import com.gobarber.domain.shared.errors.InvalidUserError;

class UserTest extends BaseTest<User.Factory> {
  private Either<AppError, User> response;
  private User currentResponse;

  @BeforeEach
  void setUp() {
    sut = new User.Factory();
    response = this.sut.create(new User.CreateProps(name, email, password, location));

    if (response instanceof Either.Left<AppError, User> left) {
      System.out.println("ERRO AO CRIAR USER: " + left.value().getMessage());
    }

    currentResponse = ((Either.Right<AppError, User>) response).value();
  }

  @Test
  void mustReturnInvalidNameErrorWhenNameIsInvalid() {
    var response = this.sut.create(new User.CreateProps(invalidName, email, password, location));

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<AppError, User> left) {
      assertInstanceOf(InvalidNameError.class, left.value());
    }
  }

  @Test
  void mustNotUpdateUserWhenCurrentUserIsNull() {
    var updatedProps = User.UpdateProps.builder().name(newName).build();

    var updatedResponse = this.sut.update(null, updatedProps);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, User> left) {
      assertInstanceOf(InvalidUserError.class, left.value());
      assertEquals(InvalidUserError.Reason.MISSING_ID, left.value().reason);
      assertEquals(InvalidUserError.missingId().getMessage(), left.value().getMessage());
    }
  }

  @Test
  void mustNotUpdateWhenBuilderIsEmpty() {
    var emptyProps = User.UpdateProps.builder().build();

    var updatedResponse = this.sut.update(currentResponse, emptyProps);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, User> left) {
      assertInstanceOf(InvalidUserError.class, left.value());
      assertEquals(InvalidUserError.Reason.EMPTY_PROPS, left.value().reason);
      assertEquals(InvalidUserError.emptyProps().getMessage(), left.value().getMessage());
    }
  }

  @Test
  void mustNotUpdateUserWhenDataIsInvalid() {
    var updatedResponse = this.sut.update(currentResponse, new User.UpdateProps("Ja", newPassword, newLocation));

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, User> left) {
      assertInstanceOf(InvalidNameError.class, left.value());
    }
  }

  @Test
  void mustCreateAnUserWithValidData() {
    assertTrue(response.isRight());
    assertNotNull(currentResponse.getId());
    assertEquals(name, currentResponse.name.value);
    assertEquals(email, currentResponse.email.value);
    assertEquals(password, currentResponse.password);
    assertEquals(location, currentResponse.location.value);
  }

  @Test
  void mustUpdateOnlyPasswordAndLocationUsingBuilder() {
    var updatedProps = User.UpdateProps.builder().password(newPassword).location(newLocation).build();

    var updatedResponse = this.sut.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    User updatedUser = ((Either.Right<AppError, User>) updatedResponse).value();

    assertNotNull(updatedUser.getId());
    assertEquals(currentResponse.getId(), updatedUser.getId());
    assertNotEquals(currentResponse.password, updatedUser.password);
    assertNotEquals(currentResponse.location.value, updatedUser.location.value);
    assertEquals(name, updatedUser.name.value);
    assertEquals(email, updatedUser.email.value);
    assertEquals(newPassword, updatedUser.password);
    assertEquals(newLocation, updatedUser.location.value);
  }

  @Test
  void mustUpdateUserWhenDataIsValid() {
    var updatedResponse = this.sut.update(currentResponse, new User.UpdateProps(newName, newPassword, newLocation));

    assertTrue(updatedResponse.isRight());

    User updatedUser = ((Either.Right<AppError, User>) updatedResponse).value();

    assertNotNull(updatedUser.getId());
    assertEquals(currentResponse.getId(), updatedUser.getId());
    assertNotEquals(currentResponse.name.value, updatedUser.name.value);
    assertNotEquals(currentResponse.password, updatedUser.password);
    assertNotEquals(currentResponse.location.value, updatedUser.location.value);
    assertEquals(newName, updatedUser.name.value);
    assertEquals(email, updatedUser.email.value);
    assertEquals(newPassword, updatedUser.password);
    assertEquals(newLocation, updatedUser.location.value);
  }
}

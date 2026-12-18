
package com.gobarber.domain.entities;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import com.gobarber.shared.BaseTest;

import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;

import com.gobarber.domain.shared.errors.InvalidNameError;
import com.gobarber.domain.shared.errors.InvalidLocationError;
import com.gobarber.domain.shared.errors.InvalidBarberError;

class BarberTest extends BaseTest<Barber.Factory> {
  private final Barber.Factory barberFactory = new Barber.Factory();

  private Either<AppError, Barber> response;
  private Barber currentResponse;

  @BeforeEach
  void setUp() {
    sut = new Barber.Factory();
    response = this.sut
        .create(new Barber.CreateProps(barberName, barberLocation, description, openAtNight, openOnWeekends, userId));
    currentResponse = ((Either.Right<AppError, Barber>) response).value();
  }

  // Create Barber Tests
  @Test
  void mustReturnInvalidNameErrorWhenBarberNameIsInvalid() {
    var response = this.sut
        .create(new Barber.CreateProps(invalidName, barberLocation, description, openAtNight, openOnWeekends, userId));

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidNameError.class, left.value());
    }
  }

  @Test
  void mustReturnInvalidLocationErrorWhenBarberLocationIsInvalid() {
    var response = this.sut
        .create(new Barber.CreateProps(barberName, " ", description, openAtNight, openOnWeekends, userId));

    assertTrue(response.isLeft());

    if (response instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidLocationError.class, left.value());
    }
  }

  @Test
  void mustCreateABarberWithValidData() {
    assertTrue(response.isRight());
    assertNotNull(currentResponse.getId());
    assertEquals(barberName, currentResponse.name.value);
    assertEquals(barberLocation, currentResponse.location.value);
    assertEquals(description, currentResponse.description.value);
    assertEquals(openAtNight, currentResponse.openAtNight);
    assertEquals(openOnWeekends, currentResponse.openOnWeekends);
    assertEquals(userId, currentResponse.userId);
  }

  @Test
  void mustCreateABarberThatDoesNotOpenAtNightNorOnWeekends() {
    var createResponse = this.sut
        .create(new Barber.CreateProps(barberName, barberLocation, description, false, false, userId));

    assertTrue(createResponse.isRight());

    Barber barber = ((Either.Right<AppError, Barber>) createResponse).value();

    assertFalse(barber.openAtNight);
    assertFalse(barber.openOnWeekends);
  }

  // Shouldn't Update Barber Tests
  @Test
  void mustNotUpdateBarberWhenCurrentBarberIsNull() {
    var updatedProps = Barber.UpdateProps.builder().name(newBarberName).build();

    var updatedResponse = this.sut.update(null, updatedProps);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidBarberError.class, left.value());
      assertEquals(InvalidBarberError.Reason.MISSING_ID, left.value().reason);
      assertEquals(InvalidBarberError.missingId().getMessage(), left.value().getMessage());
    }
  }

  @Test
  void mustNotUpdateWhenBuilderIsEmpty() {
    var emptyProps = Barber.UpdateProps.builder().build();

    var updatedResponse = this.sut.update(currentResponse, emptyProps);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidBarberError.class, left.value());
      assertEquals(InvalidBarberError.Reason.EMPTY_PROPS, left.value().reason);
      assertEquals(InvalidBarberError.emptyProps().getMessage(), left.value().getMessage());
    }
  }

  @Test
  void mustNotUpdateWhenPropsAreNull() {
    var updatedResponse = this.sut.update(currentResponse, null);

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidBarberError.class, left.value());
      assertEquals(InvalidBarberError.Reason.EMPTY_PROPS, left.value().reason);
      assertEquals(InvalidBarberError.emptyProps().getMessage(), left.value().getMessage());
    }
  }

  @Test
  void mustNotUpdateBarberWhenDataIsInvalid() {
    var updatedResponse = this.sut.update(currentResponse,
        new Barber.UpdateProps(invalidName, newBarberLocation, newDescription, false, false));

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidNameError.class, left.value());
    }
  }

  @Test
  void mustNotUpdateBarberWhenLocationIsInvalid() {
    String invalidLocation = "a".repeat(256);

    var updatedResponse = this.sut.update(currentResponse,
        new Barber.UpdateProps(null, invalidLocation, null, null, null));

    assertTrue(updatedResponse.isLeft());

    if (updatedResponse instanceof Either.Left<AppError, Barber> left) {
      assertInstanceOf(InvalidLocationError.class, left.value());
    }
  }

  // Should Update Barber Tests
  @Test
  void mustUpdateOnlyLocationAndDescriptionUsingBuilder() {
    var updatedProps = Barber.UpdateProps.builder().location(newBarberLocation).description(newDescription).build();

    var updatedResponse = this.sut.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertNotNull(updatedBarber.getId());
    assertEquals(currentResponse.getId(), updatedBarber.getId());
    assertNotEquals(currentResponse.location.value, updatedBarber.location.value);
    assertNotEquals(currentResponse.description.value, updatedBarber.description.value);
    assertEquals(barberName, updatedBarber.name.value); // Unchanged data
    assertEquals(openAtNight, updatedBarber.openAtNight);
    assertEquals(openOnWeekends, updatedBarber.openOnWeekends);
    assertEquals(userId, updatedBarber.userId);
    assertEquals(newBarberLocation, updatedBarber.location.value); // New data
    assertEquals(newDescription, updatedBarber.description.value);
  }

  @Test
  void mustUpdateBarberWhenDataIsValid() {
    var updatedResponse = this.sut.update(currentResponse,
        new Barber.UpdateProps(newBarberName, newBarberLocation, newDescription, false, false));

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertNotNull(updatedBarber.getId());
    assertEquals(currentResponse.getId(), updatedBarber.getId());
    assertNotEquals(currentResponse.name.value, updatedBarber.name.value);
    assertNotEquals(currentResponse.location.value, updatedBarber.location.value);
    assertNotEquals(currentResponse.description.value, updatedBarber.description.value);
    assertEquals(newBarberName, updatedBarber.name.value);
    assertEquals(newBarberLocation, updatedBarber.location.value);
    assertEquals(newDescription, updatedBarber.description.value);
    assertFalse(updatedBarber.openAtNight);
    assertFalse(updatedBarber.openOnWeekends);
    assertEquals(userId, updatedBarber.userId); // Immutable data
  }

  @Test
  void mustUpdateOnlyOpenAtNightWhenItIsFalse() {
    var updatedProps = Barber.UpdateProps.builder().openAtNight(false).build();

    var updatedResponse = this.sut.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertFalse(updatedBarber.openAtNight);
  }

  @Test
  void mustKeepOpenOnWeekendsWhenOnlyOpenAtNightIsUpdated() {
    var updatedProps = Barber.UpdateProps.builder().openAtNight(false).build();

    var updatedResponse = this.sut.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertFalse(updatedBarber.openAtNight);
    assertTrue(updatedBarber.openOnWeekends);
    assertEquals(barberName, updatedBarber.name.value);
    assertEquals(barberLocation, updatedBarber.location.value);
    assertEquals(description, updatedBarber.description.value);
  }

  @Test
  void mustKeepUserIdWhenBarberIsUpdated() {
    var updatedProps = Barber.UpdateProps.builder().name(newBarberName).build();

    var updatedResponse = this.sut.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertEquals(userId, updatedBarber.userId);
    assertEquals(newBarberName, updatedBarber.name.value);
  }

  @Test
  void mustNotChangeTheCurrentBarberWhenUpdating() {
    var updatedProps = Barber.UpdateProps.builder().name(newBarberName).location(newBarberLocation).openAtNight(false)
        .build();

    var updatedResponse = this.sut.update(currentResponse, updatedProps);

    assertTrue(updatedResponse.isRight());

    Barber updatedBarber = ((Either.Right<AppError, Barber>) updatedResponse).value();

    assertNotSame(currentResponse, updatedBarber);
    assertEquals(barberName, currentResponse.name.value);
    assertEquals(barberLocation, currentResponse.location.value);
    assertTrue(currentResponse.openAtNight);
  }
}

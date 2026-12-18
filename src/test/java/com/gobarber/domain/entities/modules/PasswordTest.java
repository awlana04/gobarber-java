package com.gobarber.domain.entities.modules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidPasswordError;
import com.gobarber.shared.BaseTest;

class PasswordTest extends BaseTest {

  private final Password.Factory factory = new Password.Factory();

  @Test
  void shouldNotCreatePasswordWithNullValue() {
    assertTrue(factory.create(null).isLeft());
  }

  @Test
  void shouldNotCreatePasswordWithBlankValue() {
    assertTrue(factory.create("").isLeft());
    assertTrue(factory.create("        ").isLeft());
  }

  @Test
  void shouldNotCreatePasswordWithLessThan8Characters() {
    assertTrue(factory.create("1234567").isLeft());
  }

  @Test
  void shouldNotCreatePasswordWithMoreThan128Characters() {
    assertTrue(factory.create("a".repeat(129)).isLeft());
  }

  @Test
  void shouldCreatePasswordWith8Characters() {
    assertTrue(factory.create("12345678").isRight());
  }

  @Test
  void shouldCreatePasswordWith128Characters() {
    assertTrue(factory.create("a".repeat(128)).isRight());
  }

  @Test
  void shouldPreserveSpacesInPassword() {
    String passwordWithSpaces = "  12345678  ";

    var result = factory.create(passwordWithSpaces);

    assertTrue(result.isRight());

    var validPassword = ((Either.Right<InvalidPasswordError, Password>) result).value();

    assertEquals(passwordWithSpaces, validPassword.value);
  }
}

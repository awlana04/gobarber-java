
package com.gobarber.domain.entities.modules;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidLocationError;
import com.gobarber.shared.BaseTest;

class LocationTest extends BaseTest {

  private final Location.Factory factory = new Location.Factory();

  @Test
  void shouldNotCreateLocationWithNullValue() {
    assertTrue(factory.create(null).isLeft());
  }

  @Test
  void shouldNotCreateLocationWithBlankValue() {
    assertTrue(factory.create("   ").isLeft());
  }

  @Test
  void shouldNotCreateLocationWithMoreThan255Characters() {
    assertTrue(factory.create("a".repeat(256)).isLeft());
  }

  @Test
  void shouldCreateLocationWithValidValue() {
    assertTrue(factory.create(location).isRight());
  }

  @Test
  void shouldTrimLocation() {
    var result = factory.create("  Belém  ");

    assertTrue(result.isRight());

    var validLocation = ((Either.Right<InvalidLocationError, Location>) result).value();

    assertEquals("Belém", validLocation.value);
  }

  @Test
  void shouldCreateLocationWith255Characters() {
    assertTrue(factory.create("a".repeat(255)).isRight());
  }
}

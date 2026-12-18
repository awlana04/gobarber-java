
package com.gobarber.domain.entities.modules;

import com.gobarber.domain.bases.ValueObject;
import com.gobarber.domain.interfaces.ValueObjectFactory;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidLocationError;

public class Location extends ValueObject<String> {

  private static final int MAX_LENGTH = 255;

  private Location(String location) {
    super(location);
  }

  public static class Factory implements ValueObjectFactory<Location, String> {

    @Override
    public Either<InvalidLocationError, Location> create(String location) {
      if (location == null || location.isBlank()) {
        return Either.left(InvalidLocationError.empty());
      }

      String trimmed = location.trim();

      if (trimmed.length() > MAX_LENGTH) {
        return Either.left(InvalidLocationError.tooLong(MAX_LENGTH));
      }

      return Either.right(new Location(trimmed));
    }
  }
}

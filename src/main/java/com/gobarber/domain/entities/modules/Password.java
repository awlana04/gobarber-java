package com.gobarber.domain.entities.modules;

import com.gobarber.domain.bases.ValueObject;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidPasswordError;
import java.util.Objects;

public class Password extends ValueObject<String> {

    private static final int MIN_LENGTH = 6;
    private static final int MAX_LENGTH = 128;

    private final String value;

    private Password(String value) {
        this.value = value;
    }

    public static Either<InvalidPasswordError, Password> create(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            return Either.left(new InvalidPasswordError("Password cannot be empty"));
        }

        if (rawPassword.length() < MIN_LENGTH) {
            return Either.left(
                    new InvalidPasswordError("Password must be at least " + MIN_LENGTH + " characters long")
            );
        }

        if (rawPassword.length() > MAX_LENGTH) {
            return Either.left(
                    new InvalidPasswordError("Password must be at most " + MAX_LENGTH + " characters long")
            );
        }

        return Either.right(new Password(rawPassword));
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Password other)) return false;
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}

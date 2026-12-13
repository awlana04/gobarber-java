package com.gobarber.domain.entities.modules;

import com.gobarber.domain.bases.ValueObject;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidEmailError;
import java.util.Objects;
import java.util.regex.Pattern;

public class Email extends ValueObject<String> {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final String value;

    private Email(String value) {
        this.value = value;
    }

    public static Either<InvalidEmailError, Email> create(String rawEmail) {
        if (rawEmail == null) {
            return Either.left(new InvalidEmailError(null));
        }

        String normalized = rawEmail.trim().toLowerCase();
        if (normalized.isEmpty() || !EMAIL_PATTERN.matcher(normalized).matches()) {
            return Either.left(new InvalidEmailError(rawEmail));
        }

        return Either.right(new Email(normalized));
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Email other)) return false;
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}

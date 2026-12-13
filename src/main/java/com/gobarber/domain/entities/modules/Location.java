package com.gobarber.domain.entities.modules;

import com.gobarber.domain.bases.ValueObject;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.shared.errors.InvalidLocationError;
import java.util.Objects;

public class Location extends ValueObject<Location.Coordinates> {

    private final Coordinates value;

    private Location(Coordinates value) {
        this.value = value;
    }

    public static Either<InvalidLocationError, Location> create(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            return Either.left(new InvalidLocationError("Latitude and longitude are required"));
        }

        if (Double.isNaN(latitude) || Double.isInfinite(latitude) || latitude < -90.0 || latitude > 90.0) {
            return Either.left(new InvalidLocationError("Latitude must be between -90 and 90"));
        }

        if (Double.isNaN(longitude) || Double.isInfinite(longitude) || longitude < -180.0 || longitude > 180.0) {
            return Either.left(new InvalidLocationError("Longitude must be between -180 and 180"));
        }

        return Either.right(new Location(new Coordinates(latitude, longitude)));
    }

    public double getLatitude() {
        return value.latitude();
    }

    public double getLongitude() {
        return value.longitude();
    }

    @Override
    public Coordinates getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Location other)) return false;
        return Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    public record Coordinates(double latitude, double longitude) {
    }
}

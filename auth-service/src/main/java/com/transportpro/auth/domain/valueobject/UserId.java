package com.transportpro.auth.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

public record UserId(UUID value) {

    public UserId {
        Objects.requireNonNull(value, "UserId ne peut pas être null");
    }

    public static UserId generate()        { return new UserId(UUID.randomUUID()); }
    public static UserId of(String value)  { return new UserId(UUID.fromString(value)); }
    public static UserId of(UUID value)    { return new UserId(value); }

    public String asString() { return value.toString(); }
}

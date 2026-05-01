package com.transportpro.auth.domain.valueobject;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

public record TokenValue(String value) {

    public TokenValue {
        Objects.requireNonNull(value, "TokenValue requis");
        if (value.isBlank()) throw new IllegalArgumentException("TokenValue vide");
    }

    public static TokenValue generate() {
        byte[] bytes = new byte[64];
        new SecureRandom().nextBytes(bytes);
        return new TokenValue(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
    }

    public static TokenValue of(String value) { return new TokenValue(value); }
}

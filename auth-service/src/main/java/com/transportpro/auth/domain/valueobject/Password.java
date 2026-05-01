package com.transportpro.auth.domain.valueobject;

import com.transportpro.auth.domain.exception.WeakPasswordException;
import org.springframework.security.crypto.bcrypt.BCrypt;

import java.util.Objects;

public record Password(String hashedValue) {

    public Password {
        Objects.requireNonNull(hashedValue, "Hash mot de passe requis");
    }

    public static Password fromPlainText(String plain) {
        validate(plain);
        return new Password(BCrypt.hashpw(plain, BCrypt.gensalt(12)));
    }

    public static Password fromHash(String hash) {
        return new Password(hash);
    }

    public boolean matches(String plain) {
        if (plain == null) return false;
        return BCrypt.checkpw(plain, hashedValue);
    }

    private static void validate(String plain) {
        if (plain == null || plain.length() < 8)
            throw new WeakPasswordException("Minimum 8 caractères requis");
        if (!plain.matches(".*[A-Z].*"))
            throw new WeakPasswordException("Au moins 1 majuscule requise");
        if (!plain.matches(".*[0-9].*"))
            throw new WeakPasswordException("Au moins 1 chiffre requis");
        if (!plain.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*"))
            throw new WeakPasswordException("Au moins 1 caractère spécial requis");
    }
}

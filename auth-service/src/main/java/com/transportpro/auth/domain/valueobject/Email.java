package com.transportpro.auth.domain.valueobject;

import com.transportpro.auth.domain.exception.InvalidEmailException;

/**
 * Value Object — Email (immuable, validé à la construction)
 */
public record Email(String value) {

    private static final String REGEX = "^[\\w.+-]+@[\\w-]+\\.[a-z]{2,}$";

    public Email {
        if (value == null || value.isBlank())
            throw new InvalidEmailException("Email ne peut pas être vide");
        value = value.toLowerCase().trim();
        if (!value.matches(REGEX))
            throw new InvalidEmailException("Format email invalide : " + value);
    }

    public static Email of(String value) { return new Email(value); }
}

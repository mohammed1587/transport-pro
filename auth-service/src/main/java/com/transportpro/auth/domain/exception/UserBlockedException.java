package com.transportpro.auth.domain.exception;
import com.transportpro.auth.domain.valueobject.Email;
public class UserBlockedException extends DomainException {
    public UserBlockedException(Email e) { super("AUTH_004", "Compte bloqué : " + e.value()); }
}

package com.transportpro.auth.domain.exception;
import com.transportpro.auth.domain.valueobject.Email;
public class EmailAlreadyExistsException extends DomainException {
    public EmailAlreadyExistsException(Email e) { super("AUTH_005", "Email déjà utilisé : " + e.value()); }
}

package com.transportpro.auth.domain.exception;
public class InvalidCredentialsException extends DomainException {
    public InvalidCredentialsException() { super("AUTH_006", "Identifiants invalides"); }
}

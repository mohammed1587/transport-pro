package com.transportpro.auth.domain.exception;
public class InvalidEmailException extends DomainException {
    public InvalidEmailException(String message) { super("AUTH_001", message); }
}

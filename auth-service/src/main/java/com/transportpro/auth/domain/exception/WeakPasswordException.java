package com.transportpro.auth.domain.exception;
public class WeakPasswordException extends DomainException {
    public WeakPasswordException(String message) { super("AUTH_002", message); }
}

package com.transportpro.auth.domain.exception;
public class InvalidTokenException extends DomainException {
    public InvalidTokenException(String msg) { super("AUTH_007", msg); }
}

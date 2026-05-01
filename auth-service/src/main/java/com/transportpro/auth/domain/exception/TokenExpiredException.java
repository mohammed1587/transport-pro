package com.transportpro.auth.domain.exception;
public class TokenExpiredException extends DomainException {
    public TokenExpiredException() { super("AUTH_008", "Token expiré"); }
}

package com.transportpro.auth.domain.exception;
public class UserDeletedException extends DomainException {
    public UserDeletedException() { super("AUTH_009", "Ce compte a été supprimé"); }
}

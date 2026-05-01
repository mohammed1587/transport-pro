package com.transportpro.auth.domain.exception;
import com.transportpro.auth.domain.valueobject.Email;
import com.transportpro.auth.domain.valueobject.UserId;
public class UserNotFoundException extends DomainException {
    public UserNotFoundException(Email e) { super("AUTH_003", "Utilisateur introuvable : " + e.value()); }
    public UserNotFoundException(UserId i) { super("AUTH_003", "Utilisateur introuvable : " + i.asString()); }
}

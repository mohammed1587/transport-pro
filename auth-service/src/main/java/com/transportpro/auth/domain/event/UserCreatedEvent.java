package com.transportpro.auth.domain.event;

import com.transportpro.auth.domain.valueobject.Email;
import com.transportpro.auth.domain.valueobject.Role;
import com.transportpro.auth.domain.valueobject.UserId;
import java.time.Instant;
import java.util.UUID;

public record UserCreatedEvent(
        UUID eventId, Instant occurredAt,
        UserId userId, Email email, Role role
) implements DomainEvent {
    public UserCreatedEvent(UserId userId, Email email, Role role) {
        this(UUID.randomUUID(), Instant.now(), userId, email, role);
    }
    public String eventType()     { return "user.created"; }
    public String aggregateType() { return "User"; }
}

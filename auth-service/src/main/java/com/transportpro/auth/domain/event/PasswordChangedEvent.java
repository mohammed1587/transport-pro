package com.transportpro.auth.domain.event;

import com.transportpro.auth.domain.valueobject.UserId;
import java.time.Instant;
import java.util.UUID;

public record PasswordChangedEvent(
        UUID eventId, Instant occurredAt, UserId userId
) implements DomainEvent {
    public PasswordChangedEvent(UserId userId) {
        this(UUID.randomUUID(), Instant.now(), userId);
    }
    public String eventType()     { return "user.password_changed"; }
    public String aggregateType() { return "User"; }
}

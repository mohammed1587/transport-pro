package com.transportpro.auth.domain.event;

import com.transportpro.auth.domain.valueobject.Email;
import com.transportpro.auth.domain.valueobject.UserId;
import java.time.Instant;
import java.util.UUID;

public record UserReactivatedEvent(
        UUID eventId, Instant occurredAt,
        UserId userId, Email email
) implements DomainEvent {
    public UserReactivatedEvent(UserId userId, Email email) {
        this(UUID.randomUUID(), Instant.now(), userId, email);
    }
    public String eventType()     { return "user.reactivated"; }
    public String aggregateType() { return "User"; }
}

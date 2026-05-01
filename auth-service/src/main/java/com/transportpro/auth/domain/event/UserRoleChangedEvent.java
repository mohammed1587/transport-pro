package com.transportpro.auth.domain.event;

import com.transportpro.auth.domain.valueobject.Role;
import com.transportpro.auth.domain.valueobject.UserId;
import java.time.Instant;
import java.util.UUID;

public record UserRoleChangedEvent(
        UUID eventId, Instant occurredAt,
        UserId userId, Role oldRole, Role newRole
) implements DomainEvent {
    public UserRoleChangedEvent(UserId userId, Role oldRole, Role newRole) {
        this(UUID.randomUUID(), Instant.now(), userId, oldRole, newRole);
    }
    public String eventType()     { return "user.role_changed"; }
    public String aggregateType() { return "User"; }
}

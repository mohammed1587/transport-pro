package com.transportpro.auth.domain.event;

import com.transportpro.auth.domain.valueobject.UserId;
import java.time.Instant;
import java.util.UUID;

public record TokenRevokedEvent(
        UUID eventId, Instant occurredAt,
        UUID tokenId, UserId userId
) implements DomainEvent {
    public TokenRevokedEvent(UUID tokenId, UserId userId) {
        this(UUID.randomUUID(), Instant.now(), tokenId, userId);
    }
    public String eventType()     { return "token.revoked"; }
    public String aggregateType() { return "RefreshToken"; }
}

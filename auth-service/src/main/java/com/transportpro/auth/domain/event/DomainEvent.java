package com.transportpro.auth.domain.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Interface de base pour tous les Domain Events.
 * Immuable par convention (record).
 */
public interface DomainEvent {
    UUID    eventId();
    Instant occurredAt();
    String  eventType();
    String  aggregateType();
}

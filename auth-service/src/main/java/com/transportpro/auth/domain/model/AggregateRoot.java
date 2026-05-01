package com.transportpro.auth.domain.model;

import com.transportpro.auth.domain.event.DomainEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe de base pour tous les Aggregate Roots.
 * Centralise la gestion des Domain Events.
 */
public abstract class AggregateRoot {

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    protected void registerEvent(DomainEvent event) {
        this.domainEvents.add(event);
    }

    public List<DomainEvent> getDomainEvents() {
        return Collections.unmodifiableList(domainEvents);
    }

    public void clearDomainEvents() {
        this.domainEvents.clear();
    }

    public boolean hasDomainEvents() {
        return !domainEvents.isEmpty();
    }
}

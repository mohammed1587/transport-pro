package com.transportpro.auth.infrastructure.out.messaging.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events", indexes = {
    @Index(name = "idx_outbox_published", columnList = "published"),
    @Index(name = "idx_outbox_created",   columnList = "createdAt")
})
public class OutboxEventEntity {
    @Id UUID id;
    String aggregateType;
    String eventType;
    @Column(columnDefinition = "TEXT") String payload;
    Instant createdAt;
    boolean published = false;
    Instant publishedAt;

    public UUID    getId()            { return id; }
    public void    setId(UUID id)     { this.id = id; }
    public String  getAggregateType() { return aggregateType; }
    public void    setAggregateType(String a){ this.aggregateType = a; }
    public String  getEventType()     { return eventType; }
    public void    setEventType(String e){ this.eventType = e; }
    public String  getPayload()       { return payload; }
    public void    setPayload(String p){ this.payload = p; }
    public Instant getCreatedAt()     { return createdAt; }
    public void    setCreatedAt(Instant c){ this.createdAt = c; }
    public boolean isPublished()      { return published; }
    public void    setPublished(boolean p){ this.published = p; }
    public Instant getPublishedAt()   { return publishedAt; }
    public void    setPublishedAt(Instant p){ this.publishedAt = p; }
}

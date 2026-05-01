package com.transportpro.auth.infrastructure.out.messaging.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.transportpro.auth.domain.event.DomainEvent;
import com.transportpro.auth.domain.port.out.EventPublisher;
import com.transportpro.auth.infrastructure.out.messaging.entity.OutboxEventEntity;
import com.transportpro.auth.infrastructure.out.messaging.repository.OutboxEventRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class KafkaEventPublisher implements EventPublisher {

    private final OutboxEventRepository outboxRepo;
    private final ObjectMapper          objectMapper;

    public KafkaEventPublisher(OutboxEventRepository outboxRepo, ObjectMapper objectMapper) {
        this.outboxRepo  = outboxRepo;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void publish(DomainEvent event) {
        outboxRepo.save(toOutbox(event));
    }

    @Override
    @Transactional
    public void publishAll(List<DomainEvent> events) {
        events.stream().map(this::toOutbox).forEach(outboxRepo::save);
    }

    private OutboxEventEntity toOutbox(DomainEvent event) {
        try {
            var e = new OutboxEventEntity();
            e.setId(event.eventId());
            e.setAggregateType(event.aggregateType());
            e.setEventType(event.eventType());
            e.setPayload(objectMapper.writeValueAsString(event));
            e.setCreatedAt(Instant.now());
            e.setPublished(false);
            return e;
        } catch (Exception ex) {
            throw new RuntimeException("Erreur sérialisation event: " + event.eventType(), ex);
        }
    }
}

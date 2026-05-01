package com.transportpro.auth.infrastructure.out.messaging.scheduler;

import com.transportpro.auth.infrastructure.out.messaging.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class OutboxRelayScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelayScheduler.class);

    private final OutboxEventRepository     outboxRepo;
    private final KafkaTemplate<String,String> kafkaTemplate;

    public OutboxRelayScheduler(
            OutboxEventRepository outboxRepo,
            KafkaTemplate<String,String> kafkaTemplate
    ) {
        this.outboxRepo   = outboxRepo;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelayString = "${outbox.relay.delay-ms:5000}")
    @Transactional
    public void relay() {
        var pending = outboxRepo.findByPublishedFalseOrderByCreatedAtAsc();
        if (pending.isEmpty()) return;

        log.debug("Relaying {} outbox events", pending.size());

        pending.forEach(event -> {
            try {
                kafkaTemplate.send(event.getEventType(), event.getId().toString(), event.getPayload())
                        .whenComplete((result, ex) -> {
                            if (ex == null) {
                                event.setPublished(true);
                                event.setPublishedAt(Instant.now());
                                outboxRepo.save(event);
                                log.debug("Event published: {} {}", event.getEventType(), event.getId());
                            } else {
                                log.error("Failed to publish event {}: {}", event.getId(), ex.getMessage());
                            }
                        });
            } catch (Exception e) {
                log.error("Error relaying event {}: {}", event.getId(), e.getMessage());
            }
        });
    }
}

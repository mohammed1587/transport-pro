package com.transportpro.auth.domain.port.out;
import com.transportpro.auth.domain.event.DomainEvent;
import java.util.List;

public interface EventPublisher {
    void publish(DomainEvent event);
    void publishAll(List<DomainEvent> events);
}

package com.sergio.gym.infrastructure.out.persistence.outbox;

import com.sergio.gym.application.port.out.EventPublisher;
import com.sergio.gym.domain.events.OrderPaid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class OutboxEventPublisherAdapter implements EventPublisher {

    private final SpringDataOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void publish(OrderPaid event) {

        String json = objectMapper.writeValueAsString(event);

        OutboxEventEntity entity = new OutboxEventEntity();
        entity.setId(event.eventId());
        entity.setAggregateId(event.orderId());
        entity.setEventType("OrderPaid");
        entity.setPayload(json);
        entity.setCreatedAt(event.occurredAt());
        entity.setPublishedAt(null);

        outboxRepository.save(entity);

    }
}

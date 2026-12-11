package com.sergio.gym.infrastructure.out.messaging;

import com.sergio.gym.infrastructure.out.persistence.outbox.OutboxEventEntity;
import com.sergio.gym.infrastructure.out.persistence.outbox.SpringDataOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.internals.Topic;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRelay {

    private static final String TOPIC = "order-paid";

    private final SpringDataOutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final Clock clock;

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publishPending() {

        List<OutboxEventEntity> pending = outboxRepository.findPending(PageRequest.of(0,100));

        for (OutboxEventEntity event : pending) {
            try {
                kafkaTemplate.send(TOPIC, event.getAggregateId().toString(), event.getPayload()).join();
                event.setPublishedAt(Instant.now(clock));
            } catch (Exception e) {
                log.error("Failed to publish outbox event {}", event.getId(), e);
                break; // keep order: retry from this event on the next run
            }
        }


    }

}

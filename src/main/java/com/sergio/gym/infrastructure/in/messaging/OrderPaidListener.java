package com.sergio.gym.infrastructure.in.messaging;

import com.sergio.gym.application.port.in.HandleOrderPaidUseCase;
import com.sergio.gym.domain.events.OrderPaid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderPaidListener {

    private final HandleOrderPaidUseCase handleOrderPaidUseCase;
    private final ObjectMapper objectMapper;   // tools.jackson.databind, como en el outbox

    @KafkaListener(topics = "order-paid", groupId = "membership")
    public void on(String payload) {
        // 1. Convertir el JSON (String) en OrderPaid
        OrderPaid event = objectMapper.readValue(payload, OrderPaid.class);
        // 2. Llamar al caso de uso
        handleOrderPaidUseCase.handle(event);
        log.info("Received OrderPaid {} for member {}", event.eventId(), event.memberId());

    }
}

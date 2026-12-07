package com.sergio.gym;

import com.sergio.gym.application.port.in.PayOrderUseCase;
import com.sergio.gym.application.port.out.OrderRepository;
import com.sergio.gym.domain.enums.OrderStatus;
import com.sergio.gym.domain.models.Order;
import com.sergio.gym.domain.models.OrderItem;
import com.sergio.gym.domain.valueobjects.Price;
import com.sergio.gym.infrastructure.out.persistence.outbox.OutboxEventEntity;
import com.sergio.gym.infrastructure.out.persistence.outbox.SpringDataOutboxRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class PayOrderTest {

    @Autowired PayOrderUseCase payOrder;
    @Autowired OrderRepository orderRepository;
    @Autowired SpringDataOutboxRepository outboxRepository;

    @Test
    void payingSavesTheOrderAndOneOutboxEventEvenIfPaidTwice() {
        Order order = new Order(UUID.randomUUID(), UUID.randomUUID());
        order.addItem(new OrderItem(UUID.randomUUID(), "Monthly plan", new Price(new BigDecimal("30000"))));
        orderRepository.save(order);

        payOrder.pay(order.getId());
        payOrder.pay(order.getId());   // segundo click: no tiene que publicar otro evento

        Order loaded = orderRepository.findById(order.getId()).orElseThrow();
        assertEquals(OrderStatus.PAID, loaded.getStatus());

        List<OutboxEventEntity> events = outboxRepository.findAll().stream()
                .filter(e -> e.getAggregateId().equals(order.getId()))
                .toList();

        assertEquals(1, events.size(), "Only one OrderPaid event should be in the outbox");
        assertEquals("OrderPaid", events.get(0).getEventType());
        assertNull(events.get(0).getPublishedAt(), "It should still be pending");
        System.out.println("Payload: " + events.get(0).getPayload());
    }
}
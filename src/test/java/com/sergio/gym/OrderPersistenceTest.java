package com.sergio.gym;

import com.sergio.gym.application.port.out.OrderRepository;
import com.sergio.gym.domain.enums.OrderStatus;
import com.sergio.gym.domain.models.Order;
import com.sergio.gym.domain.models.OrderItem;
import com.sergio.gym.domain.valueobjects.Price;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.UUID;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class OrderPersistenceTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void savesAndLoadsAnOrderWithItsItems() {
        Order order = new Order(UUID.randomUUID(), UUID.randomUUID());
        order.addItem(new OrderItem(UUID.randomUUID(), "Monthly plan", new Price(new BigDecimal("30000"))));
        order.addItem(new OrderItem(UUID.randomUUID(), "Locker", new Price(new BigDecimal("5000"))));
        order.pay();

        orderRepository.save(order);
        Order loaded = orderRepository.findById(order.getId()).orElseThrow();

        assertEquals(OrderStatus.PAID, loaded.getStatus());
        assertEquals(2, loaded.getItems().size());
        assertEquals(new Price(new BigDecimal("35000")), loaded.total());

    }
}

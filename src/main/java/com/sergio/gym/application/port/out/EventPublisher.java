package com.sergio.gym.application.port.out;

import com.sergio.gym.domain.events.OrderPaid;

public interface EventPublisher {
    void publish(OrderPaid event);
}

package com.sergio.gym.application.port.in;

import com.sergio.gym.domain.events.OrderPaid;

public interface HandleOrderPaidUseCase {
    void handle(OrderPaid event);
}

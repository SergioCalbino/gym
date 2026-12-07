package com.sergio.gym.application.port.in;

import com.sergio.gym.domain.models.Order;

import java.util.UUID;

public interface PayOrderUseCase {
    Order pay(UUID orderId);
}

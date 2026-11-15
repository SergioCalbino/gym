package com.sergio.gym.infrastructure.out.persistence.order;

import com.sergio.gym.application.port.out.OrderRepository;
import com.sergio.gym.domain.models.Order;

import java.util.Optional;
import java.util.UUID;

public class OrderRepositoryAdapter implements OrderRepository {

    @Override
    public void save(Order order) {

    }

    @Override
    public Optional<Order> findById(UUID id) {
        return Optional.empty();
    }
}

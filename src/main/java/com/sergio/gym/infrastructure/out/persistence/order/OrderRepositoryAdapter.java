package com.sergio.gym.infrastructure.out.persistence.order;

import com.sergio.gym.application.port.out.OrderRepository;
import com.sergio.gym.domain.models.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private final SpringOrderRepository springOrderRepository;

    @Override
    public void save(Order order) {
        springOrderRepository.save(OrderMapper.toEntity(order));
    }

    @Override
    public Optional<Order> findById(UUID id) {
        Optional<Order> order = springOrderRepository.findWithItemsById(id).map(OrderMapper::toDomain);
        return order;


    }

    @Override
    public Optional<Order> findByIdForUpdate(UUID id) {
        Optional<Order> order = springOrderRepository.findByIdForUpdate(id)
                .map(OrderMapper::toDomain);
        return order;
    }
}

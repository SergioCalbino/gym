package com.sergio.gym.infrastructure.out.persistence.order;


import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringOrderRepository extends JpaRepository<OrderEntity, UUID> {
}

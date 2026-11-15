package com.sergio.gym.infrastructure.out.persistence.order;

import com.sergio.gym.domain.models.Order;
import com.sergio.gym.domain.models.OrderItem;
import com.sergio.gym.domain.valueobjects.Price;

import java.util.List;

public class OrderMapper {

    public static OrderEntity toEntity(Order order){
        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setId(order.getId());
        orderEntity.setMemberId(order.getMemberId());
        orderEntity.setStatus(order.getStatus());

        for (OrderItem item : order.getItems()) {
            orderEntity.addItem(toItemEntity(item));

        }
        return orderEntity;
    };

    public static Order toDomain(OrderEntity entity){
        List<OrderItem> items = entity.getItems().stream()
                .map(OrderMapper::toDomainItem)
                .toList();

        return Order.restore(
                entity.getId(),
                entity.getMemberId(),
                entity.getStatus(),
                items
        );
    }

    private static OrderItem toDomainItem(OrderItemEntity itemEntity) {
        return new OrderItem(                                // construyo el ítem del dominio
                itemEntity.getId(),
                itemEntity.getDescription(),
                new Price(itemEntity.getPrice())             // el precio ENTRA al dominio → new Price
        );
    }

    private static OrderItemEntity toItemEntity(OrderItem orderItem){
        OrderItemEntity itemEntity = new OrderItemEntity();
        itemEntity.setId(orderItem.getId());
        itemEntity.setDescription(orderItem.getDescription());
        itemEntity.setPrice(orderItem.getPrice().value());
        return itemEntity;
    }
}

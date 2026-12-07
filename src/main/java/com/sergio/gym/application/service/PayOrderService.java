package com.sergio.gym.application.service;

import com.sergio.gym.application.port.in.PayOrderUseCase;
import com.sergio.gym.application.port.out.EventPublisher;
import com.sergio.gym.application.port.out.OrderRepository;
import com.sergio.gym.domain.enums.OrderStatus;
import com.sergio.gym.domain.events.OrderPaid;
import com.sergio.gym.domain.exceptions.OrderNotFoundException;
import com.sergio.gym.domain.models.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional   // Todo o nada: la orden pagada y el evento en el outbox se guardan juntos.
// Además, el bloqueo de findByIdForUpdate dura hasta el commit.
public class PayOrderService implements PayOrderUseCase {

    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;
    private final Clock clock;

    @Override
    public Order pay(UUID orderId) {
        // CONCURRENCIA: bloquea la fila de la orden (SELECT ... FOR UPDATE).
        // Si llegan dos pagos a la vez, el segundo espera a que termine el primero.
        Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

        // IDEMPOTENCIA: si ya está pagada (doble click o reintento), se devuelve tal cual,
        // sin volver a pagar ni publicar otro evento.
        if (order.getStatus() == OrderStatus.PAID) {
            return order;
        }

        order.pay();   // la regla vive en el dominio: no se paga una orden vacía
        orderRepository.save(order);

        // OUTBOX: no publica en Kafka. Guarda el evento en outbox_event, dentro de esta
        // misma transacción. Un relay lo manda a Kafka después.
        eventPublisher.publish(new OrderPaid(
                UUID.randomUUID(),           // eventId: el consumidor lo usa para no procesarlo dos veces
                order.getId(),
                order.getMemberId(),
                order.total().value(),       // sale del dominio → .value()
                Instant.now(clock)
        ));

        return order;
    }
}
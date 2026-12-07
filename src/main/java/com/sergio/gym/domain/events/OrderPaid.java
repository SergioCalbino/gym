package com.sergio.gym.domain.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderPaid(
        UUID eventId,
        UUID orderId,
        UUID memberId,
        BigDecimal total,
        Instant occurredAt
) {
    public OrderPaid {
        if (eventId == null) throw new IllegalArgumentException("eventId cannot be null");
        if (orderId == null) throw new IllegalArgumentException("orderId cannot be null");
        if (memberId == null) throw new IllegalArgumentException("memberId cannot be null");
        if (total == null) throw new IllegalArgumentException("Total cannot be null");
        if (occurredAt == null) throw new IllegalArgumentException("occurredAt cannot be null");
    }
}

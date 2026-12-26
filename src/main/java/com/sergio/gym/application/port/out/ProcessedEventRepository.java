package com.sergio.gym.application.port.out;

import java.time.Instant;
import java.util.UUID;

public interface ProcessedEventRepository {
    boolean markAsProcessed(UUID eventId, Instant processedAt);
}

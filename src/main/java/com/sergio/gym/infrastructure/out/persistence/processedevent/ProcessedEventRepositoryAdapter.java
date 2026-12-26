package com.sergio.gym.infrastructure.out.persistence.processedevent;

import com.sergio.gym.application.port.out.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProcessedEventRepositoryAdapter implements ProcessedEventRepository {

    private final SpringDataProcessedEventRepository springDataProcessedEventRepository;

    @Override
    public boolean markAsProcessed(UUID eventId, Instant processedAt) {
        return springDataProcessedEventRepository.insertIfAbsent(eventId, processedAt) == 1;
    }
}

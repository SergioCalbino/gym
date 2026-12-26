package com.sergio.gym.application.service;

import com.sergio.gym.application.port.in.HandleOrderPaidUseCase;
import com.sergio.gym.application.port.out.MembershipRepository;
import com.sergio.gym.application.port.out.ProcessedEventRepository;
import com.sergio.gym.domain.events.OrderPaid;
import com.sergio.gym.domain.models.Membership;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;


@Service
@RequiredArgsConstructor
@Transactional
public class HandleOrderPaidService implements HandleOrderPaidUseCase {

    private final ProcessedEventRepository processedEventRepository;
    private final MembershipRepository membershipRepository;
    private final Clock clock;

    @Override
    public void handle(OrderPaid event) {
        Instant now = clock.instant();
        if (!processedEventRepository.markAsProcessed(event.eventId(), now)) {
            return;   // ya estaba → duplicado
        }
        Optional<Membership> membership = membershipRepository.findByMemberIdForUpdate(event.memberId());
        if (membership.isPresent()) {
            Membership existing = membership.get();
            existing.extend(now);
            membershipRepository.save(existing);
        } else {
            Membership created = Membership.create(event.memberId(), now);
            membershipRepository.save(created);
        }
    }
}

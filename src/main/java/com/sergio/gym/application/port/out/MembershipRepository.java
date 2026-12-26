package com.sergio.gym.application.port.out;

import com.sergio.gym.domain.models.Membership;

import java.util.Optional;
import java.util.UUID;

public interface MembershipRepository {
    Membership save(Membership membership);
    Optional<Membership> findByMemberIdForUpdate(UUID mermberId);
}

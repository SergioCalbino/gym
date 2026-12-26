package com.sergio.gym.infrastructure.out.persistence.membership;

import com.sergio.gym.application.port.out.MembershipRepository;
import com.sergio.gym.domain.models.Membership;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MembershipRepositoryAdapter implements MembershipRepository {

    private final SpringDataMembershipRepository springDataMembershipRepository;

    @Override
    public Membership save(Membership membership) {
        MembershipEntity membershipEntity = MembershipMapper.toEntity(membership);
        MembershipEntity saved = springDataMembershipRepository.save(membershipEntity);
        return MembershipMapper.toDomain(saved);
    }

    @Override
    public Optional<Membership> findByMemberIdForUpdate(UUID memberId) {
        Optional<Membership> membership = springDataMembershipRepository.findByMemberIdForUpdate(memberId)
                .map( (membershipEntity)-> MembershipMapper.toDomain(membershipEntity));
        return membership;
    }
}

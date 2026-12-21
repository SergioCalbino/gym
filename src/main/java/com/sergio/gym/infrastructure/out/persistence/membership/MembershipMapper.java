package com.sergio.gym.infrastructure.out.persistence.membership;

import com.sergio.gym.domain.models.Membership;

public class MembershipMapper {

    public static MembershipEntity toEntity(Membership membership) {
        MembershipEntity entity = new MembershipEntity();
        entity.setId(membership.getId());
        entity.setMemberId(membership.getMemberId());
        entity.setStatus(membership.getStatus());
        entity.setValidUntil(membership.getValidUntil());
        return entity;
    }

    public static Membership toDomain(MembershipEntity entity) {
        return Membership.restore(
                entity.getId(),
                entity.getMemberId(),
                entity.getStatus(),
                entity.getValidUntil()
        );
    }
}

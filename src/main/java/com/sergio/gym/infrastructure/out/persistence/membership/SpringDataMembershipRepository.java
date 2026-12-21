package com.sergio.gym.infrastructure.out.persistence.membership;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataMembershipRepository extends JpaRepository<MembershipEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM MembershipEntity m WHERE m.memberId = :memberId")
    Optional<MembershipEntity> findByMemberIdForUpdate(@Param("memberId") UUID memberId);

}

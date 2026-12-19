package com.sergio.gym.domain.models;

import com.sergio.gym.domain.enums.MembershipStatus;
import lombok.Getter;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Getter
public class Membership {

    private static final Duration PERIOD = Duration.ofDays(30);
    private final UUID id;
    private final UUID memberId;
    private MembershipStatus status;
    private Instant validUntil;



    private Membership(UUID id, UUID memberId, MembershipStatus status, Instant validUntil) {
        if (id == null) {
            throw new IllegalArgumentException("id must be null");
        }
        if (memberId == null) {
            throw new IllegalArgumentException("memberId must be null");
        }

        if (status == null) {
            throw new IllegalArgumentException("Status must not be null");
        }
        if (validUntil == null) {
            throw new IllegalArgumentException("validUntil must not be null");
        }
        this.id = id;
        this.memberId = memberId;
        this.status = status;
        this.validUntil = validUntil;
    }

    public static Membership create(UUID memberId, Instant now) {
        return new Membership(UUID.randomUUID(), memberId, MembershipStatus.ACTIVE, now.plus(PERIOD));
    }

    public void extend(Instant now) {
        Instant base = validUntil.isAfter(now) ? validUntil : now;
        validUntil = base.plus(PERIOD);
        status = MembershipStatus.ACTIVE;
    }

    public static Membership restore (UUID id, UUID memberId, MembershipStatus status, Instant validUntil) {
        return new Membership(id, memberId, status, validUntil);
    }

}

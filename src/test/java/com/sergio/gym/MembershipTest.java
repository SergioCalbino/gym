package com.sergio.gym;

import com.sergio.gym.domain.enums.MembershipStatus;
import com.sergio.gym.domain.models.Membership;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MembershipTest {

    private static final Instant NOW = Instant.parse("2026-12-19T12:00:00Z");
    private static final Duration PERIOD = Duration.ofDays(30);

    @Test
    void createStartsActiveFor30DaysFromNow() {
        UUID memberId = UUID.randomUUID();

        Membership membership = Membership.create(memberId, NOW);

        assertNotNull(membership.getId());
        assertEquals(memberId, membership.getMemberId());
        assertEquals(MembershipStatus.ACTIVE, membership.getStatus());
        assertEquals(NOW.plus(PERIOD), membership.getValidUntil());
    }

    @Test
    void extendAddsFromValidUntilWhenStillActive() {
        Instant validUntil = NOW.plus(Duration.ofDays(6));   // le quedan 6 días
        Membership membership = Membership.restore(UUID.randomUUID(), UUID.randomUUID(), MembershipStatus.ACTIVE, validUntil);

        membership.extend(NOW);

        assertEquals(validUntil.plus(PERIOD), membership.getValidUntil());   // no pierde los 6 días
    }

    @Test
    void extendAddsFromNowWhenExpired() {
        Instant validUntil = NOW.minus(Duration.ofDays(18));   // venció hace 18 días
        Membership membership = Membership.restore(UUID.randomUUID(), UUID.randomUUID(), MembershipStatus.EXPIRED, validUntil);

        membership.extend(NOW);

        assertEquals(NOW.plus(PERIOD), membership.getValidUntil());
        assertEquals(MembershipStatus.ACTIVE, membership.getStatus());   // se reactiva
    }

    @Test
    void extendingTwiceAddsTwoPeriods() {
        Membership membership = Membership.create(UUID.randomUUID(), NOW);

        membership.extend(NOW);

        assertEquals(NOW.plus(PERIOD).plus(PERIOD), membership.getValidUntil());
    }

    @Test
    void createRejectsNullMember() {
        assertThrows(IllegalArgumentException.class, () -> Membership.create(null, NOW));
    }
}

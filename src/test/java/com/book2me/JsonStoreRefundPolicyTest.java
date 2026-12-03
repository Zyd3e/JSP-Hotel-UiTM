package com.book2me;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

final class JsonStoreRefundPolicyTest {
    @Test
    void refundIsEligibleAtOrBeforeThe24HourCutoff() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 3, 10, 0);

        assertTrue(JsonStore.refundEligible(now.plusHours(24), now));
        assertTrue(JsonStore.refundEligible(now.plusHours(25), now));
    }

    @Test
    void refundIsNotEligibleInsideThe24HourWindow() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 3, 10, 0);

        assertFalse(JsonStore.refundEligible(now.plusHours(23), now));
        assertFalse(JsonStore.refundEligible(now.minusMinutes(1), now));
    }
}

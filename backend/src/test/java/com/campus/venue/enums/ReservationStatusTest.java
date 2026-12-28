package com.campus.venue.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 预约状态机单元测试：验证合法与非法状态迁移
 */
class ReservationStatusTest {

    @Test
    void pendingCanTransitToApprovedRejectedCancelled() {
        assertTrue(ReservationStatus.PENDING.canTransitTo(ReservationStatus.APPROVED));
        assertTrue(ReservationStatus.PENDING.canTransitTo(ReservationStatus.REJECTED));
        assertTrue(ReservationStatus.PENDING.canTransitTo(ReservationStatus.CANCELLED));
        assertFalse(ReservationStatus.PENDING.canTransitTo(ReservationStatus.COMPLETED));
        assertFalse(ReservationStatus.PENDING.canTransitTo(ReservationStatus.PENDING));
    }

    @Test
    void approvedCanTransitToCompletedCancelled() {
        assertTrue(ReservationStatus.APPROVED.canTransitTo(ReservationStatus.COMPLETED));
        assertTrue(ReservationStatus.APPROVED.canTransitTo(ReservationStatus.CANCELLED));
        assertFalse(ReservationStatus.APPROVED.canTransitTo(ReservationStatus.APPROVED));
        assertFalse(ReservationStatus.APPROVED.canTransitTo(ReservationStatus.REJECTED));
    }

    @Test
    void terminalStatusesCannotTransit() {
        for (ReservationStatus target : ReservationStatus.values()) {
            assertFalse(ReservationStatus.REJECTED.canTransitTo(target));
            assertFalse(ReservationStatus.CANCELLED.canTransitTo(target));
            assertFalse(ReservationStatus.COMPLETED.canTransitTo(target));
        }
    }
}

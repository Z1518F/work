package com.campus.venue.enums;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * 预约状态机：PENDING（待审批）、APPROVED（已通过）、REJECTED（已驳回）、CANCELLED（已取消）、COMPLETED（已完成）。
 * 合法迁移：PENDING -> APPROVED / REJECTED / CANCELLED；APPROVED -> COMPLETED / CANCELLED；其余为终态。
 */
public enum ReservationStatus {
    PENDING, APPROVED, REJECTED, CANCELLED, COMPLETED;

    private static final Map<ReservationStatus, Set<ReservationStatus>> TRANSITIONS =
            Map.of(
                    PENDING, EnumSet.of(APPROVED, REJECTED, CANCELLED),
                    APPROVED, EnumSet.of(COMPLETED, CANCELLED),
                    REJECTED, EnumSet.noneOf(ReservationStatus.class),
                    CANCELLED, EnumSet.noneOf(ReservationStatus.class),
                    COMPLETED, EnumSet.noneOf(ReservationStatus.class));

    public boolean canTransitTo(ReservationStatus target) {
        return TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
    }
}

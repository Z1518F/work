package com.campus.venue.vo;

import lombok.Data;

import java.util.List;

/**
 * 统计概览：预约状态分布、场地使用情况与近期预约
 */
@Data
public class StatsVO {

    private long totalReservations;
    private long pendingCount;
    private long approvedCount;
    private long completedCount;
    private long rejectedCount;
    private long cancelledCount;
    private long totalVenues;
    private long totalUsers;
    private List<StatusCountVO> statusDistribution;
    private List<VenueUsageVO> venueUsage;
    private List<ReservationVO> recentReservations;
}

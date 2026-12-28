package com.campus.venue.service.impl;

import com.campus.venue.enums.ReservationStatus;
import com.campus.venue.mapper.ReservationMapper;
import com.campus.venue.mapper.SysUserMapper;
import com.campus.venue.mapper.VenueMapper;
import com.campus.venue.service.StatsService;
import com.campus.venue.vo.StatsVO;
import com.campus.venue.vo.StatusCountVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计概览：预约状态分布、场地使用情况与近期预约
 */
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final ReservationMapper reservationMapper;
    private final VenueMapper venueMapper;
    private final SysUserMapper userMapper;

    @Override
    public StatsVO overview() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (ReservationStatus status : ReservationStatus.values()) {
            counts.put(status.name(), 0L);
        }
        for (StatusCountVO item : reservationMapper.countByStatus()) {
            if (item.getStatus() != null) {
                counts.put(item.getStatus(), item.getCount() == null ? 0L : item.getCount());
            }
        }
        List<StatusCountVO> distribution = new ArrayList<>();
        long total = 0;
        for (ReservationStatus status : ReservationStatus.values()) {
            StatusCountVO item = new StatusCountVO();
            item.setStatus(status.name());
            item.setCount(counts.get(status.name()));
            distribution.add(item);
            total += counts.get(status.name());
        }

        StatsVO vo = new StatsVO();
        vo.setTotalReservations(total);
        vo.setPendingCount(counts.get(ReservationStatus.PENDING.name()));
        vo.setApprovedCount(counts.get(ReservationStatus.APPROVED.name()));
        vo.setCompletedCount(counts.get(ReservationStatus.COMPLETED.name()));
        vo.setRejectedCount(counts.get(ReservationStatus.REJECTED.name()));
        vo.setCancelledCount(counts.get(ReservationStatus.CANCELLED.name()));
        vo.setTotalVenues(venueMapper.selectCount(null));
        vo.setTotalUsers(userMapper.selectCount(null));
        vo.setStatusDistribution(distribution);
        vo.setVenueUsage(reservationMapper.selectVenueUsage());
        vo.setRecentReservations(reservationMapper.selectRecent(5));
        return vo;
    }
}

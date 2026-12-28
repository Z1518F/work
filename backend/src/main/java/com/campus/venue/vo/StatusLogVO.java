package com.campus.venue.vo;

import com.campus.venue.entity.ReservationStatusLog;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StatusLogVO {

    private Long id;
    private Long reservationId;
    private Long operatorId;
    private String operatorName;
    private String fromStatus;
    private String toStatus;
    private String remark;
    private LocalDateTime createdAt;

    public static StatusLogVO from(ReservationStatusLog log) {
        StatusLogVO vo = new StatusLogVO();
        vo.setId(log.getId());
        vo.setReservationId(log.getReservationId());
        vo.setOperatorId(log.getOperatorId());
        vo.setFromStatus(log.getFromStatus());
        vo.setToStatus(log.getToStatus());
        vo.setRemark(log.getRemark());
        vo.setCreatedAt(log.getCreatedAt());
        return vo;
    }
}

package com.campus.venue.vo;

import com.campus.venue.entity.Reservation;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约展示对象：在预约实体字段之外增加场地名称、申请人姓名等展示字段
 */
@Data
public class ReservationVO {

    private Long id;
    private String reservationNo;
    private Long venueId;
    private String venueName;
    private String venueLocation;
    private Long userId;
    private String applicantName;
    private String title;
    private String purpose;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private Long reviewerId;
    private String reviewerName;
    private String reviewRemark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ReservationVO from(Reservation r) {
        ReservationVO vo = new ReservationVO();
        vo.setId(r.getId());
        vo.setReservationNo(r.getReservationNo());
        vo.setVenueId(r.getVenueId());
        vo.setUserId(r.getUserId());
        vo.setTitle(r.getTitle());
        vo.setPurpose(r.getPurpose());
        vo.setStartTime(r.getStartTime());
        vo.setEndTime(r.getEndTime());
        vo.setStatus(r.getStatus());
        vo.setReviewerId(r.getReviewerId());
        vo.setReviewRemark(r.getReviewRemark());
        vo.setCreatedAt(r.getCreatedAt());
        vo.setUpdatedAt(r.getUpdatedAt());
        return vo;
    }
}

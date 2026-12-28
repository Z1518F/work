package com.campus.venue.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class ReservationQuery {

    @Min(value = 1, message = "页码最小为 1")
    private long page = 1;

    @Min(value = 1, message = "每页条数最小为 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    private long size = 10;

    /** 状态：PENDING / APPROVED / REJECTED / CANCELLED / COMPLETED */
    private String status;

    private Long venueId;

    /** 申请用户 ID，仅对拥有 reservation:view:all 权限的用户生效 */
    private Long userId;

    /** 开始日期范围：开始时间不早于 startDate */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startDate;

    /** 结束日期范围：结束时间不晚于 endDate */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endDate;

    /** 关键字：匹配活动名称或预约单号 */
    private String keyword;
}

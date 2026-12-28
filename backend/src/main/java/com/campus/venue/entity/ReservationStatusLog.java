package com.campus.venue.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@TableName("reservation_status_log")
public class ReservationStatusLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long reservationId;

    private Long operatorId;

    /** 原状态，提交申请时为空 */
    private String fromStatus;

    private String toStatus;

    private String remark;

    @TableField(insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createdAt;

    public ReservationStatusLog(Long reservationId, Long operatorId, String fromStatus,
                                String toStatus, String remark) {
        this.reservationId = reservationId;
        this.operatorId = operatorId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.remark = remark;
    }
}

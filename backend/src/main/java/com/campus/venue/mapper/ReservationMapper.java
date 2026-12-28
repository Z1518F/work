package com.campus.venue.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.campus.venue.entity.Reservation;
import com.campus.venue.vo.ReservationVO;
import com.campus.venue.vo.StatusCountVO;
import com.campus.venue.vo.VenueUsageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预约数据访问：带展示字段的分页查询、时间冲突检测与统计查询定义在 resources/mapper/ReservationMapper.xml
 */
@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {

    IPage<ReservationVO> selectPageVO(IPage<ReservationVO> page, @Param(Constants.WRAPPER) Wrapper<Reservation> wrapper);

    ReservationVO selectVOById(@Param("id") Long id);

    /** 统计与给定时间段重叠的有效预约（PENDING、APPROVED）数量 */
    long countConflicts(@Param("venueId") Long venueId,
                        @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime,
                        @Param("excludeId") Long excludeId);

    /** 行锁：防止并发重复审批 */
    @Select("SELECT * FROM reservation WHERE id = #{id} FOR UPDATE")
    Reservation selectByIdForUpdate(@Param("id") Long id);

    List<ReservationVO> selectRecent(@Param("limit") int limit);

    List<VenueUsageVO> selectVenueUsage();

    List<StatusCountVO> countByStatus();
}

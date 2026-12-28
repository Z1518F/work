package com.campus.venue.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.venue.common.BusinessException;
import com.campus.venue.common.ErrorCode;
import com.campus.venue.common.PageResult;
import com.campus.venue.dto.ReservationCreateDTO;
import com.campus.venue.dto.ReservationQuery;
import com.campus.venue.entity.Reservation;
import com.campus.venue.entity.ReservationStatusLog;
import com.campus.venue.entity.SysUser;
import com.campus.venue.entity.Venue;
import com.campus.venue.enums.ReservationStatus;
import com.campus.venue.mapper.ReservationMapper;
import com.campus.venue.mapper.ReservationStatusLogMapper;
import com.campus.venue.mapper.SysUserMapper;
import com.campus.venue.mapper.VenueMapper;
import com.campus.venue.security.LoginUser;
import com.campus.venue.service.ReservationService;
import com.campus.venue.vo.ReservationVO;
import com.campus.venue.vo.StatusLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 预约业务：提交、修改、取消、审批通过/驳回、完成；状态机校验、时间冲突检测、数据归属校验与状态日志。
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReservationServiceImpl implements ReservationService {

    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ReservationMapper reservationMapper;
    private final ReservationStatusLogMapper statusLogMapper;
    private final VenueMapper venueMapper;
    private final SysUserMapper userMapper;

    @Override
    public ReservationVO create(ReservationCreateDTO dto, Long userId) {
        Venue venue = venueMapper.selectById(dto.getVenueId());
        if (venue == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "场地不存在");
        }
        if (venue.getStatus() == null || venue.getStatus() != 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "该场地已停用，无法预约");
        }
        // 对场地记录加排他行锁，使同一场地的预约写入串行化，避免并发下两个请求同时通过冲突检测
        venueMapper.lockById(dto.getVenueId());
        if (reservationMapper.countConflicts(dto.getVenueId(), dto.getStartTime(), dto.getEndTime(), null) > 0) {
            throw new BusinessException(ErrorCode.TIME_CONFLICT);
        }
        Reservation r = new Reservation();
        r.setReservationNo(generateReservationNo());
        r.setVenueId(dto.getVenueId());
        r.setUserId(userId);
        r.setTitle(dto.getTitle().trim());
        r.setPurpose(dto.getPurpose());
        r.setStartTime(dto.getStartTime());
        r.setEndTime(dto.getEndTime());
        r.setStatus(ReservationStatus.PENDING.name());
        reservationMapper.insert(r);
        statusLogMapper.insert(new ReservationStatusLog(r.getId(), userId, null,
                ReservationStatus.PENDING.name(), "提交预约申请"));
        return ReservationVO.from(r);
    }

    @Override
    public ReservationVO update(Long id, ReservationCreateDTO dto, LoginUser current) {
        Reservation r = reservationMapper.selectByIdForUpdate(id);
        if (r == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "预约不存在");
        }
        if (!Objects.equals(r.getUserId(), current.getUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (!ReservationStatus.PENDING.name().equals(r.getStatus())) {
            throw new BusinessException(ErrorCode.ILLEGAL_STATUS_TRANSITION, "只有待审批的预约可以修改");
        }
        Venue venue = venueMapper.selectById(dto.getVenueId());
        if (venue == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "场地不存在");
        }
        if (venue.getStatus() == null || venue.getStatus() != 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "该场地已停用，无法预约");
        }
        venueMapper.lockById(dto.getVenueId());
        if (reservationMapper.countConflicts(dto.getVenueId(), dto.getStartTime(), dto.getEndTime(), id) > 0) {
            throw new BusinessException(ErrorCode.TIME_CONFLICT);
        }
        r.setVenueId(dto.getVenueId());
        r.setTitle(dto.getTitle().trim());
        r.setPurpose(dto.getPurpose());
        r.setStartTime(dto.getStartTime());
        r.setEndTime(dto.getEndTime());
        reservationMapper.updateById(r);
        return ReservationVO.from(r);
    }

    @Override
    public ReservationVO cancel(Long id, String remark, LoginUser current) {
        Reservation r = reservationMapper.selectByIdForUpdate(id);
        if (r == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "预约不存在");
        }
        boolean isOwner = Objects.equals(r.getUserId(), current.getUserId());
        if (!isOwner && !current.hasAuthority("reservation:view:all")) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        // 已通过的预约只有活动开始前才允许取消
        if (ReservationStatus.APPROVED.name().equals(r.getStatus())
                && LocalDateTime.now().isAfter(r.getStartTime())) {
            throw new BusinessException(ErrorCode.CANCEL_NOT_ALLOWED);
        }
        String cancelRemark = StringUtils.hasText(remark) ? remark.trim() : "取消预约";
        return transit(id, ReservationStatus.CANCELLED, cancelRemark, current.getUserId());
    }

    @Override
    public ReservationVO approve(Long id, Long operatorId) {
        return transit(id, ReservationStatus.APPROVED, "审批通过", operatorId);
    }

    @Override
    public ReservationVO reject(Long id, String remark, Long operatorId) {
        return transit(id, ReservationStatus.REJECTED, remark, operatorId);
    }

    @Override
    public ReservationVO complete(Long id, Long operatorId) {
        return transit(id, ReservationStatus.COMPLETED, "活动完成", operatorId);
    }

    /**
     * 统一的状态迁移方法：行锁 -> 合法性校验 -> （审批通过时）冲突检测 -> 更新预约 -> 写入状态日志
     */
    @Transactional
    public ReservationVO transit(Long id, ReservationStatus target, String remark,
                                 Long operatorId) {
        Reservation r = reservationMapper.selectByIdForUpdate(id);     // 行锁，防止并发重复审批
        if (r == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        ReservationStatus from = ReservationStatus.valueOf(r.getStatus());
        if (!from.canTransitTo(target)) {                 // 非法状态跳转，返回 HTTP 409
            throw new BusinessException(ErrorCode.ILLEGAL_STATUS_TRANSITION);
        }
        if (target == ReservationStatus.APPROVED) {
            venueMapper.lockById(r.getVenueId());          // 对场地加排他行锁
            if (hasConflict(r)) {                          // 审批前再次检测冲突
                throw new BusinessException(ErrorCode.TIME_CONFLICT);
            }
        }
        r.setStatus(target.name());
        r.setReviewerId(operatorId);
        r.setReviewRemark(remark);
        reservationMapper.updateById(r);
        statusLogMapper.insert(new ReservationStatusLog(r.getId(), operatorId,
                from.name(), target.name(), remark));
        return ReservationVO.from(r);
    }

    private boolean hasConflict(Reservation r) {
        return reservationMapper.countConflicts(r.getVenueId(), r.getStartTime(),
                r.getEndTime(), r.getId()) > 0;
    }

    @Override
    public PageResult<ReservationVO> page(ReservationQuery query, LoginUser current) {
        if (!current.hasAuthority("reservation:view:all")) {
            query.setUserId(current.getUserId());               // 忽略前端传入的 userId
        }
        Page<ReservationVO> page = new Page<>(query.getPage(), query.getSize());
        ReservationQuery q = query;
        LambdaQueryWrapper<Reservation> wrapper = Wrappers.lambdaQuery(Reservation.class)
                .eq(q.getUserId() != null, Reservation::getUserId, q.getUserId())
                .eq(StringUtils.hasText(q.getStatus()),
                        Reservation::getStatus, q.getStatus())
                .eq(q.getVenueId() != null, Reservation::getVenueId, q.getVenueId())
                .ge(q.getStartDate() != null,
                        Reservation::getStartTime, q.getStartDate())
                .le(q.getEndDate() != null,
                        Reservation::getEndTime, q.getEndDate())
                .and(StringUtils.hasText(q.getKeyword()), w -> w
                        .like(Reservation::getTitle, q.getKeyword())
                        .or().like(Reservation::getReservationNo, q.getKeyword()))
                .orderByDesc(Reservation::getCreatedAt)
                .orderByDesc(Reservation::getId);
        return PageResult.of(reservationMapper.selectPageVO(page, wrapper));
    }

    @Override
    public ReservationVO detail(Long id, LoginUser current) {
        getOwnedReservation(id, current);
        return reservationMapper.selectVOById(id);
    }

    @Override
    public List<StatusLogVO> logs(Long id, LoginUser current) {
        getOwnedReservation(id, current);
        List<ReservationStatusLog> logs = statusLogMapper.selectList(
                Wrappers.lambdaQuery(ReservationStatusLog.class)
                        .eq(ReservationStatusLog::getReservationId, id)
                        .orderByAsc(ReservationStatusLog::getId));
        Map<Long, String> operatorNames = new HashMap<>();
        for (ReservationStatusLog log : logs) {
            Long operatorId = log.getOperatorId();
            if (operatorId != null && !operatorNames.containsKey(operatorId)) {
                SysUser operator = userMapper.selectById(operatorId);
                String name = operator == null ? null
                        : (StringUtils.hasText(operator.getRealName()) ? operator.getRealName() : operator.getUsername());
                operatorNames.put(operatorId, name);
            }
        }
        return logs.stream().map(log -> {
            StatusLogVO vo = StatusLogVO.from(log);
            vo.setOperatorName(log.getOperatorId() == null ? null : operatorNames.get(log.getOperatorId()));
            return vo;
        }).collect(Collectors.toList());
    }

    // 数据归属校验：功能权限由 @PreAuthorize 保证，此处校验资源归属，防止水平越权
    private Reservation getOwnedReservation(Long id, LoginUser current) {
        Reservation r = reservationMapper.selectById(id);
        if (r == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        boolean isOwner = Objects.equals(r.getUserId(), current.getUserId());
        boolean canViewAll = current.hasAuthority("reservation:view:all");
        if (!isOwner && !canViewAll) {                           // 普通用户访问他人数据
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        return r;
    }

    private String generateReservationNo() {
        return "RV" + LocalDateTime.now().format(NO_FORMATTER) + String.format("%03d", RANDOM.nextInt(1000));
    }
}

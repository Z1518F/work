package com.campus.venue.controller;

import com.campus.venue.common.PageResult;
import com.campus.venue.common.R;
import com.campus.venue.common.SecurityUtils;
import com.campus.venue.dto.CancelDTO;
import com.campus.venue.dto.RejectDTO;
import com.campus.venue.dto.ReservationCreateDTO;
import com.campus.venue.dto.ReservationQuery;
import com.campus.venue.service.ReservationService;
import com.campus.venue.vo.ReservationVO;
import com.campus.venue.vo.StatusLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "预约管理")
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @Operation(summary = "提交预约申请")
    @PreAuthorize("hasAuthority('reservation:create')")
    public R<ReservationVO> create(@Valid @RequestBody ReservationCreateDTO dto) {
        return R.ok(reservationService.create(dto, SecurityUtils.currentUserId()));
    }

    @GetMapping
    @Operation(summary = "分页查询预约，普通用户仅返回本人预约")
    @PreAuthorize("hasAuthority('reservation:list')")
    public R<PageResult<ReservationVO>> page(@Valid ReservationQuery query) {
        return R.ok(reservationService.page(query, SecurityUtils.currentUser()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查看预约详情，执行数据归属校验")
    @PreAuthorize("hasAuthority('reservation:list')")
    public R<ReservationVO> detail(@PathVariable Long id) {
        return R.ok(reservationService.detail(id, SecurityUtils.currentUser()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改本人待审批预约")
    @PreAuthorize("hasAuthority('reservation:create')")
    public R<ReservationVO> update(@PathVariable Long id, @Valid @RequestBody ReservationCreateDTO dto) {
        return R.ok(reservationService.update(id, dto, SecurityUtils.currentUser()));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消待审批或已通过的预约")
    @PreAuthorize("hasAuthority('reservation:cancel')")
    public R<ReservationVO> cancel(@PathVariable Long id,
                                   @Valid @RequestBody(required = false) CancelDTO dto) {
        String remark = dto == null ? null : dto.getRemark();
        return R.ok(reservationService.cancel(id, remark, SecurityUtils.currentUser()));
    }

    @PostMapping("/{id}/approve")
    @Operation(summary = "审批通过预约，校验状态与时间冲突")
    @PreAuthorize("hasAuthority('reservation:approve')")
    public R<ReservationVO> approve(@PathVariable Long id) {
        return R.ok(reservationService.approve(id, SecurityUtils.currentUserId()));
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "审批驳回预约，必须填写驳回原因")
    @PreAuthorize("hasAuthority('reservation:reject')")
    public R<ReservationVO> reject(@PathVariable Long id, @Valid @RequestBody RejectDTO dto) {
        return R.ok(reservationService.reject(id, dto.getRemark().trim(), SecurityUtils.currentUserId()));
    }

    @PostMapping("/{id}/complete")
    @Operation(summary = "将已通过的预约标记为已完成")
    @PreAuthorize("hasAuthority('reservation:complete')")
    public R<ReservationVO> complete(@PathVariable Long id) {
        return R.ok(reservationService.complete(id, SecurityUtils.currentUserId()));
    }

    @GetMapping("/{id}/logs")
    @Operation(summary = "查询预约的状态流转日志")
    @PreAuthorize("hasAuthority('reservation:list')")
    public R<List<StatusLogVO>> logs(@PathVariable Long id) {
        return R.ok(reservationService.logs(id, SecurityUtils.currentUser()));
    }
}

package com.campus.venue.controller;

import com.campus.venue.common.PageResult;
import com.campus.venue.common.R;
import com.campus.venue.dto.VenueQuery;
import com.campus.venue.dto.VenueSaveDTO;
import com.campus.venue.service.VenueService;
import com.campus.venue.vo.VenueVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/venues")
@RequiredArgsConstructor
@Tag(name = "场地管理")
public class VenueController {

    private final VenueService venueService;

    @GetMapping
    @Operation(summary = "分页查询场地，支持分类、关键字、状态、最小容纳人数筛选（公开）")
    public R<PageResult<VenueVO>> page(@Valid VenueQuery query) {
        return R.ok(venueService.page(query));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查看场地详情（公开）")
    public R<VenueVO> detail(@PathVariable Long id) {
        return R.ok(venueService.detail(id));
    }

    @PostMapping
    @Operation(summary = "新增场地")
    @PreAuthorize("hasAuthority('venue:manage')")
    public R<Void> create(@Valid @RequestBody VenueSaveDTO dto) {
        venueService.create(dto);
        return R.ok();
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改场地信息")
    @PreAuthorize("hasAuthority('venue:manage')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody VenueSaveDTO dto) {
        venueService.update(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除场地，存在预约记录时拒绝")
    @PreAuthorize("hasAuthority('venue:manage')")
    public R<Void> delete(@PathVariable Long id) {
        venueService.delete(id);
        return R.ok();
    }
}

package com.campus.venue.controller;

import com.campus.venue.common.R;
import com.campus.venue.service.StatsService;
import com.campus.venue.vo.StatsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@Tag(name = "统计")
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/overview")
    @Operation(summary = "统计概览：状态分布、场地使用率与近期预约")
    @PreAuthorize("hasAuthority('stats:view')")
    public R<StatsVO> overview() {
        return R.ok(statsService.overview());
    }
}

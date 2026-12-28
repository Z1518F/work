package com.campus.venue.controller;

import com.campus.venue.common.R;
import com.campus.venue.service.SysRoleService;
import com.campus.venue.vo.PermissionVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
@Tag(name = "角色与权限管理")
public class PermissionController {

    private final SysRoleService roleService;

    @GetMapping
    @Operation(summary = "查询全部权限，用于角色权限配置")
    @PreAuthorize("hasAuthority('role:list')")
    public R<List<PermissionVO>> list() {
        return R.ok(roleService.listPermissions());
    }
}

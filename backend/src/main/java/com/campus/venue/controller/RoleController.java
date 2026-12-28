package com.campus.venue.controller;

import com.campus.venue.common.R;
import com.campus.venue.dto.AssignPermsDTO;
import com.campus.venue.dto.RoleSaveDTO;
import com.campus.venue.service.SysRoleService;
import com.campus.venue.vo.RoleVO;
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
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "角色与权限管理")
public class RoleController {

    private final SysRoleService roleService;

    @GetMapping
    @Operation(summary = "查询角色列表及其权限")
    @PreAuthorize("hasAuthority('role:list')")
    public R<List<RoleVO>> list() {
        return R.ok(roleService.list());
    }

    @PostMapping
    @Operation(summary = "新增角色")
    @PreAuthorize("hasAuthority('role:manage')")
    public R<Void> create(@Valid @RequestBody RoleSaveDTO dto) {
        roleService.create(dto);
        return R.ok();
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改角色名称、描述与状态")
    @PreAuthorize("hasAuthority('role:manage')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody RoleSaveDTO dto) {
        roleService.update(id, dto);
        return R.ok();
    }

    @PutMapping("/{id}/permissions")
    @Operation(summary = "为角色分配权限，下一次请求即时生效")
    @PreAuthorize("hasAuthority('role:assign-perm')")
    public R<Void> assignPermissions(@PathVariable Long id, @Valid @RequestBody AssignPermsDTO dto) {
        roleService.assignPermissions(id, dto.getPermissionIds());
        return R.ok();
    }
}

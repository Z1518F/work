package com.campus.venue.controller;

import com.campus.venue.common.PageResult;
import com.campus.venue.common.R;
import com.campus.venue.dto.AssignRolesDTO;
import com.campus.venue.dto.UserCreateDTO;
import com.campus.venue.dto.UserQuery;
import com.campus.venue.dto.UserUpdateDTO;
import com.campus.venue.service.SysUserService;
import com.campus.venue.vo.UserVO;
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

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "用户管理")
public class UserController {

    private final SysUserService userService;

    @GetMapping
    @Operation(summary = "分页查询用户，支持 keyword 与 status 筛选")
    @PreAuthorize("hasAuthority('user:list')")
    public R<PageResult<UserVO>> page(@Valid UserQuery query) {
        return R.ok(userService.page(query));
    }

    @PostMapping
    @Operation(summary = "新增用户并为其分配角色")
    @PreAuthorize("hasAuthority('user:create')")
    public R<Void> create(@Valid @RequestBody UserCreateDTO dto) {
        userService.create(dto);
        return R.ok();
    }

    @PutMapping("/{id}")
    @Operation(summary = "修改用户资料，启用或禁用账号")
    @PreAuthorize("hasAuthority('user:update')")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO dto) {
        userService.update(id, dto);
        return R.ok();
    }

    @PutMapping("/{id}/roles")
    @Operation(summary = "为用户分配一个或多个角色")
    @PreAuthorize("hasAuthority('user:assign-role')")
    public R<Void> assignRoles(@PathVariable Long id, @Valid @RequestBody AssignRolesDTO dto) {
        userService.assignRoles(id, dto.getRoleIds());
        return R.ok();
    }
}
